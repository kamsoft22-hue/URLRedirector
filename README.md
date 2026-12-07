# QuickRoute

QuickRoute is an Android application that receives an HTTP/HTTPS link
through Android Share or Process Text and opens the corresponding
Cloudflare Worker URL directly in Google Chrome.

## Features
- Android Share target
- Process Text target
- HTTP and HTTPS URL validation
- Cloudflare Worker integration
- Direct Google Chrome launch
- Automated Debug APK build using GitHub Actions

## Worker
https://wild-fire-8ac0.kamsoft22.workers.dev/view

The selected URL is passed as the `url` query parameter.

## Requirements
- Android 8.0 or newer
- Google Chrome installed

## Build
Push this repository to GitHub. GitHub Actions builds the Debug APK.
Open the Actions tab and download the `QuickRoute-debug-APK` artifact.

## Application ID
`com.kamsoft.quickroute`

## Important
The APK produced by this workflow is a debug build, not a Play Store
release. The workflow and app have not been tested on a physical device.
