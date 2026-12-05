# ScreenInfo
Android screen info tool for developers.

Heavily inspired by very useful, but unfortunately no longer supported app [CB Screen Resolution][1].

This application:
- displays the screen resolution (width and height) in dp (density-independent pixels) and physical pixels, drawn as dimension lines with arrows,
- displays size, density, orientation and aspect ratio screen characteristics (see [Supporting Multiple Screens][2]),
- displays the physical screen size (diagonal) in inches and centimeters,
- displays the approximate pixel density of the panel (ppi) at its native resolution, comparable with the value in device specifications,
- shows/hides the status bar and navigation bar by tapping the screen and displays the current state; the dimensions always show the area available to the app (with hidden bars including the display cutout area),
- shows/hides the toolbar,
- reacts to orientation changes,
- displays 3 text sizes preview (20sp, 16sp, 12sp).

![][3]
![][7]
![][8]

## Requirements

Android 6.0 (API 23) or newer.

## Build

    ./gradlew assembleDebug    # build the debug APK
    ./gradlew installDebug     # install it on a connected device

Requires JDK 21 (e.g. the JetBrains Runtime bundled with Android Studio) and the Android SDK platform 37.

## Developed By

Miroslav Michalec <michalec.miroslav@gmail.com>

[Inloop apps][5] on Google Play Store

Inloop [Android tools & libs][6]

## License

    Copyright 2015,2026 Miroslav Michalec

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.



[1]: https://play.google.com/store/apps/details?id=com.cbsb.screenresolution
[2]: http://developer.android.com/guide/practices/screens_support.html
[3]: https://github.com/ForestTree/ScreenInfo/blob/master/ScreenInfo1.png
[4]: https://www.inloop.eu
[5]: https://play.google.com/store/apps/developer?id=Inloop,+s.r.o.
[6]: https://inloop.github.io/
[7]: https://github.com/ForestTree/ScreenInfo/blob/master/ScreenInfo2.png
[8]: https://github.com/ForestTree/ScreenInfo/blob/master/ScreenInfo3.png
