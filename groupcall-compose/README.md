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
3. Sign in on each device with your application ID, a user ID, and the access token of the user.
4. On one device, tap **Create** under **Create a room**. The room ID is shown with a copy button.
5. On the other devices, type the room ID under **Enter with room ID**, tap **Enter**, check the camera, and tap
   **Enter**. The room ID can also be shared from **Participants** > **Share room ID** in the room.

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. Create test users with an access token in a test application:

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create a user, and issue an access token for the user.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

Replace `YOUR_ORG_ID` and `YOUR_APP_ID` in the next command. Make sure that `YOUR_APP_ID` is the ID of a test application, not a production application. The command saves the response, which contains the `access_token` of the new user, to a file. Delete the file when you no longer need it:

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id USER_ID --nickname NICKNAME --issue-access-token true --secret-output ~/sendbird-test-user.json --yes
```

Enter the user ID and the access token on the sign-in screen. The sample saves the token on the device and signs in automatically after the app restarts. Signing out deletes it.

**In production, your app must get the token of the signed-in user from your own server**, which issues it with the Platform API, and get a new one when it expires. Never put a Platform API token in your app.

Before you launch your app, make sure that **Access token permission** is **Deny login**, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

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
