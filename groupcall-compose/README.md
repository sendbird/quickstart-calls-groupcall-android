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

**This setting is off by default. Turn it on only to run this sample without an access token.** If you enter an access token on the sign-in screen, you don't need to change it.

| Setting | Default | For this sample |
|---|---|---|
| Sign in without a token | Off (**Deny login**) | On (**Read & Write**) |

Use a test application only. Never turn this on in a production application.

- **With the dashboard**: go to **Settings > Application > Security** of your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), set **Access token permission** to **Read & Write**, and save.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

Replace `YOUR_ORG_ID` and `YOUR_APP_ID` in the next commands. Make sure that `YOUR_APP_ID` is the ID of a test application, not a production application:

```bash
# Allow sign-in without a token (0: allow, 1: read only, 2: deny, the default)
sendbird app auth-policy set --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --guest-user-policy 0 --yes
```

When you finish testing, turn it off again on the same dashboard page or with the CLI:

```bash
sendbird app auth-policy set --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --guest-user-policy 2 --yes
```

Before you launch your app, set **Access token permission** to **Deny login** and
[authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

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
