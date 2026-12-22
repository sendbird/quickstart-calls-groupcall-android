# Sendbird Calls Group call for Android — Jetpack Compose sample

This sample shows how to build group calls (rooms) with the
[Sendbird Calls SDK for Android](https://sendbird.com/docs/calls/v1/android/getting-started/about-calls-sdk)
in an app built with Jetpack Compose.
Its screens look the same as the sample at the root of this repository, which is built with Android Views.

## Features

- Sign in with an application ID and user ID
- Create a room for up to 6 participants with video and enter it, or enter a room with its ID
- Check the camera and choose to enter with the microphone or camera off
- Group call screen: participant grid, mute, camera on/off, camera switch, audio output, room information and
  participant list
- Keep the group call running in the background with a foreground service and an ongoing notification

## Requirements

- Android Studio 2025.3 or higher (Android Gradle Plugin 9.1 support)
- JDK 17 or higher
- Android 7.0 (API level 24) or higher
- A Sendbird application with Calls enabled, and at least two users

## Run the sample

1. Open this `groupcall-compose` folder in Android Studio.
2. Run the `app` configuration on two or more devices.
3. Sign in on each device with your application ID and a user ID (and an access token if your application requires one).
4. On one device, tap **Create** under **Create a room**. The room ID is shown with a copy button.
5. On the other devices, type the room ID under **Enter with room ID**, tap **Enter**, check the camera, and tap
   **Enter**. The room ID can also be shared from **Participants** > **Share room ID** in the room.

For security, signing in without a token is turned off by default in new Sendbird applications.
To sign in without an access token, **Settings > Application > Security > Access token permission** on Sendbird Dashboard
must be **Read & Write**. Use this setting for testing only, and set it to **Deny login** before you launch your app.
See [User Authentication](https://sendbird.com/docs/security/documentation/app/user-authentication).

You can also change this setting with the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart) 0.7.0 or later, which requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x). `sendbird setup` signs you in and lets you select an organization and an application. Select your **test application** and save it as the default, because the next command changes the selected application:

```bash
npm install -g @sendbird/cli@latest
sendbird setup
sendbird app auth-policy set --guest-user-policy 0 --yes
```

To turn this setting off again, run the last command with `--guest-user-policy 2`.

## Where the SDK is used

All calls to the SDK are marked with `// [Calls]`.

| File | What it shows |
|---|---|
| `calls/RoomsManager.kt` | `SendBirdCall.init()`, `authenticate()`, `deauthenticate()`, `createRoom()`, `fetchRoomById()`, `Room.enter()` |
| `calls/RoomSession.kt` | `RoomListener`, mute, camera, audio output, `Participant.videoView`, `Room.exit()` |
| `service/RoomService.kt` | The foreground service and the ongoing group call notification |
| `ui/room/ParticipantGrid.kt` | Showing each participant's `SendBirdVideoView` in Compose with `AndroidView` |
| `ui/preview/CameraPreview.kt` | Camera preview before entering, with CameraX's Compose viewfinder |

## How a group call flows through the app

- `RoomsManager` keeps the room the user is in (`activeRoom`), not the screen. The group call continues when the app
  goes to the background, and the app returns to the room when it is opened again.
- Each participant tile sets its own `SendBirdVideoView` on the participant (`participant.videoView = view`) while it
  is on screen, and sets `null` when it leaves, which lets the SDK release the view.
- `RoomService` shows an ongoing notification while the user is in a room. Tapping it opens the room.
