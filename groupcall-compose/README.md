# Sendbird Calls Group call for Android — Jetpack Compose sample

This sample shows how to build group calls (rooms) with the
[Sendbird Calls SDK for Android](https://sendbird.com/docs/calls/v1/android/getting-started/about-calls-sdk)
in an app built with Jetpack Compose.
Its screens look the same as the sample at the root of this repository, which is built with Android Views.

## Features

- Sign in with an application ID, user ID, and access token
- Create a room for up to 6 participants with video and enter it, or enter a room with its ID
- Check the camera and choose to enter with the microphone or camera off
- Group call screen: participant grid, mute, camera on/off, camera switch, audio output, room information and
  participant list
- Keep the group call running in the background with a foreground service and an ongoing notification

## Requirements

- Android Studio 2025.3 or higher (Android Gradle Plugin 9.1 support)
- JDK 17 or higher
- Android SDK Platform 37 and the included Gradle 9.8.2 wrapper
- Android 7.0 (API level 24) or higher
- A Sendbird application with Calls enabled, and at least two users

## Run the sample

1. Open this `groupcall-compose` folder in Android Studio.
2. Run the `app` configuration on two or more devices.
3. Sign in on each device with your application ID, a user ID, and the access token of the user.
4. On one device, tap **Create** under **Create a room**. The room ID is shown with a copy button.
5. On the other devices, type the room ID under **Enter with room ID**, tap **Enter**, check the camera, and tap
   **Enter**. The room ID can also be shared from **Participants** > **Share room ID** in the room.

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. Choose one method to create two users, `member-one` and `member-two`, in the same test application.

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create both users, and issue a separate access token for each.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

Replace `YOUR_ORG_ID` and `YOUR_APP_ID` with the IDs of your organization and test application. Run one command per missing user. Each `--secret-output` path must point to a new file. Copy the `access_token` from each private file to the matching device and delete the files after testing.

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id member-one --nickname member-one --issue-access-token true --secret-output ~/sendbird-member-one.json --yes
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id member-two --nickname member-two --issue-access-token true --secret-output ~/sendbird-member-two.json --yes
```

Sign in as `member-one` on one device and `member-two` on another using each user’s own token. The sample saves the token on the device and signs in automatically after the app restarts. Signing out deletes it.

The sample stores the access token in app-private preferences for convenience. **In production, obtain user tokens from your server**, which issues them through the Platform API. Follow your app’s secure storage policy and renew expired tokens through your server. Never embed a Platform API token in the app.

Before you launch your app, make sure that **Access token permission** is **Deny login**, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

### Troubleshooting

- **Sign-in fails.** Check that the user belongs to the application you selected. Copy only the value of `access_token` from that user’s file, without the quotes. If the token was revoked, enter a new one.
- **The CLI cannot save the token.** Choose a new file path for `--secret-output` in a private directory outside the repository. If the user already exists, use the saved token or issue a new one in the dashboard.
- **Calls is unavailable.** Confirm that Calls is enabled for the same test application in the Sendbird Dashboard.
- **Automatic sign-in fails.** Check your connection. The sample keeps the saved token on network errors and clears the saved user and token when the server rejects the credentials.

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
