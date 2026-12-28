# SENSI MESH — Netlify web project

A responsive dark/emerald SENSI MESH community chat interface, designed around the reference image. Includes a public global room, anonymous member sign-in, editable display name, live text messaging, image sharing, voice-note recording/upload, theme toggle, and installable PWA manifest.

## Important: what this build does (and does not do)

- **Works as a static Netlify website.** No build command is required.
- **Internet-wide community chat** works after you connect a Supabase project using the free tier and complete the setup below. Everyone using the same deployed site and backend sees the same public room.
- **Image and voice-note sharing** use the included Supabase Storage bucket and require the same backend setup.
- If Supabase is not configured, the site opens in preview mode. Messages are stored only in that browser and are NOT sent to other people.
- This is a web app, not an Android APK. It does not implement Bluetooth/Wi-Fi Direct multi-hop offline mesh, private one-to-one chats, push notifications, or live voice/video calls. The call icon is a placeholder. A hosted website cannot provide offline long-distance delivery when devices have no internet or relay path.

## Deploy to Netlify

1. Create a free Supabase project at https://supabase.com/ (or use an existing project).
2. In Supabase, open **Authentication → Providers → Anonymous** and enable anonymous sign-ins. This lets visitors join without email/password. You may instead add a full login system in a later version.
3. Open **SQL Editor** in Supabase, paste the full contents of `supabase-setup.sql`, and run it.
4. In Supabase, open **Project Settings → API**. Copy the Project URL and the public anon/publishable key. Never use the `service_role` key in a browser app.
5. `config.js` is prefilled with the Supabase Project URL and publishable key you provided. If you replace your Supabase project later, update those values there. The publishable key is intended for browser use; never use a secret/service_role key.
6. In Netlify, choose **Add new site → Deploy manually** and drag the whole `SENSI_MESH_Netlify` folder (or its ZIP contents) into the deploy area. Netlify will publish `index.html` directly. No build command or publish directory is needed.
7. Open the Netlify URL on two phones/browsers, tap **Join SENSI MESH**, and send a message. Both should see it in the public room.

## Project files

- `index.html` — app structure
- `styles.css` — responsive premium dark/emerald design and light theme
- `app.js` — Supabase auth, realtime public chat, media and voice-note logic
- `config.js` — public Supabase URL and anon/publishable key placeholders
- `supabase-setup.sql` — database, access policies, storage bucket, realtime setup
- `manifest.webmanifest` — installable web app metadata

## Privacy and moderation note

The global room is public to all signed-in members of your Supabase project. Do not share sensitive or private information there. This starter has no moderation/reporting or rate-limit system. Before opening it to a large public audience, add abuse controls, stronger account recovery, message deletion/moderation, upload scanning, and appropriate privacy terms. Anonymous accounts are browser/device sessions and may not be recoverable if browser data is cleared.

## Lamp authentication screen (added)

The welcome screen now uses the supplied pull-cord lamp interaction and responsive dark/gold styling. It is wired to Supabase Auth methods:

- Email + password sign-in and account creation.
- Google OAuth (`signInWithOAuth`).
- Phone SMS OTP (`signInWithOtp` and `verifyOtp`).
- The username entered during registration is stored as Supabase user metadata (`username` and `display_name`). **Username-only login is not implemented yet**: the current database schema has no safe username-to-email lookup. Sign-in currently requires the email address.

Before testing the providers, configure them in Supabase Dashboard → Authentication → Providers:

1. Enable Email. Configure email confirmation according to your preference.
2. Enable Google and add the OAuth client credentials and the Supabase callback URL to the Google OAuth client.
3. Enable Phone and configure an SMS provider. SMS OTP will not work merely by enabling the button.
4. Add your deployed site URL to Authentication → URL Configuration → Redirect URLs.

This screen uses the existing browser-safe Supabase publishable key in `config.js`. Never put a service-role or `sb_secret_` key in browser code.

## Scope / verification notes

This update is an authentication-screen integration into the existing web community-chat source. It is not yet an Instagram/WhatsApp-equivalent product, does not add private DMs, stories, reels, feed publishing, or native Bluetooth/Wi-Fi Direct transfer. Those require separate implementation milestones. JavaScript syntax was checked locally; OAuth and SMS delivery require your Supabase provider configuration and real-device testing and have not been verified here.
