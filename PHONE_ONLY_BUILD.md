# Building this app with just your Android phone (no PC)

This builds the APK on GitHub's free cloud servers. Your phone only needs to push the code and download the finished APK — it never compiles anything itself.

## 1. One-time setup on GitHub (phone browser, ~3 min)
1. Go to github.com and sign in (or create a free account).
2. Tap **+ → New repository**. Name it `just6weeks`. Keep it **Public** (simplest — free Actions minutes are unlimited for public repos). Don't add a README. Create it.
3. Go to **Settings → Developer settings → Personal access tokens → Tokens (classic) → Generate new token**.
   - Scope: check **repo**.
   - Generate, then copy the token somewhere safe (it's shown only once). This is your password substitute for pushing from Termux.

## 2. Install Termux (one app, no root needed)
Install **Termux** from F-Droid (recommended) or the Play Store.
Open it and run:
```
pkg update -y
pkg install git -y
```

## 3. Get the project onto your phone
Copy the `Just6Weeks.zip` I gave you into your phone's storage (e.g. Downloads), then in Termux:
```
termux-setup-storage      # allow storage access when prompted
cd ~/storage/downloads
unzip Just6Weeks.zip
cd Just6Weeks
```
(If `unzip` is missing: `pkg install unzip -y`)

## 4. Push it to GitHub
```
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/just6weeks.git
git push -u origin main
```
When it asks for a username/password: username is your GitHub username, password is the **token** you copied in step 1 (not your real password).

## 5. Watch the build
Go to your repo on github.com → **Actions** tab. A "Build APK" run starts automatically. It takes a few minutes.

## 6. Download and install
When the run finishes (green check), open it → scroll to **Artifacts** → tap `just6weeks-debug-apk` to download a zip → unzip it on your phone (your Files app can do this) → tap the `.apk` file inside → allow "install unknown apps" for your browser/files app if asked → Install.

You now have the app installed without ever touching a PC.

## Re-building after changes
Any time you edit files and repeat `git add . && git commit -m "..." && git push`, GitHub automatically rebuilds and a new APK artifact appears in Actions.
