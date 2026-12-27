# MacKey 1.3.0

MacKey는 갤럭시탭에서 Jump Desktop으로 맥에 원격 접속할 때 텍스트 입력과 블루투스 키보드 단축키를 편하게 사용하기 위해 만든 Android 앱입니다.

MacKey is an Android app created to make text entry and Bluetooth keyboard shortcuts more convenient when connecting from a Galaxy Tab to a Mac through Jump Desktop.

## 한국어

### 주요 기능

- Jump Desktop에서 외장 키보드의 왼쪽 Alt를 Mac의 Command, 왼쪽 Windows 키를 Option으로 변환합니다.
- 태블릿에서 두벌식 한글을 조합하고 Caps Lock 또는 한/영 키로 한글과 영문을 전환합니다.
- Windows + Backspace를 맥의 Option + Delete로 보내 이전 단어 삭제를 지원합니다.
- 외장 마우스의 뒤로·앞으로 버튼을 맥의 `⌘ + [`와 `⌘ + ]`로 변환합니다.
- 앱에서 키 테스트와 변환 일시 정지를 지원합니다. 기본 변환은 Jump Desktop과 앱의 키 테스트 창에서 동작합니다.

### 사용 방법

1. Android 13 이상 기기에 [MacKey 1.3.0 APK](MacKey-1.3.0.apk)를 설치하고 접근성 설정에서 MacKey를 켭니다.
2. Bluetooth 키보드를 태블릿에 연결하고 Jump Desktop으로 맥에 접속합니다.
3. Jump 원격 화면 아래의 키보드 버튼을 눌러 입력을 연결합니다.
4. 맥 입력 소스를 ABC로 설정하고 Caps Lock으로 MacKey의 한글과 영문을 전환합니다.

한글 입력은 마지막 음절이 확정될 때까지 잠시 기다립니다. 천천히 입력하면 자모가 분리될 수 있습니다. 맥에서 직접 한글을 조합하는 시험 기능은 이 환경에서 영문만 입력되는 문제가 확인됐습니다.

### 마우스 옆 버튼

MacKey는 외장 마우스의 뒤로·앞으로 입력을 감지합니다. Android가 버튼 신호를 MacKey에 전달하고 맥에서 사용 중인 앱이 해당 단축키를 지원해야 합니다. Jump에서 키보드 입력을 연결한 뒤 맥 브라우저에서 링크를 열고 옆 버튼을 눌러 보세요.

Jump가 닫히거나 버튼이 반응하지 않으면 MacKey에서 **마우스 호환 모드 설정**을 열고 안내에 따라 **MacKey Mouse** 입력기를 켜세요. 기본 키보드는 그대로 두세요. 호환 모드는 Jump 입력창과 키 테스트에서 외장 키보드 전용 입력기로 전환하며, 화면 키보드가 표시되지 않습니다.

MacKey는 접근성 서비스를 이용해 물리 키 입력을 처리합니다. 네트워크 권한이나 화면 콘텐츠 조회 권한은 요청하지 않습니다.

## English

### Features

- Maps the external keyboard's left Alt to Mac Command and left Windows key to Mac Option while using Jump Desktop.
- Composes Korean using the two-set layout on the tablet. Caps Lock or the Korean/English key switches between Korean and English.
- Sends Windows + Backspace as Mac Option + Delete to delete the previous word.
- Maps the Back and Forward buttons on external mice to `⌘ + [` and `⌘ + ]` on the Mac.
- Includes a key test and a pause control. The main remapping applies in Jump Desktop and the app's own test screen.

### Getting started

1. Install the [MacKey 1.3.0 APK](MacKey-1.3.0.apk) on Android 13 or later and enable MacKey in Accessibility settings.
2. Connect a Bluetooth keyboard to the tablet and connect to the Mac with Jump Desktop.
3. Activate keyboard input with the keyboard button at the bottom of the remote session.
4. Select the ABC input source on the Mac. Use Caps Lock to switch MacKey between Korean and English.

Korean composition waits briefly before sending the final syllable. Pausing while typing may cause characters to split. The experimental Mac-side composition mode produced English only in the tested setup.

### Mouse side buttons

Android must deliver the button events to MacKey, and the Mac app must support the shortcuts. With keyboard input active in Jump, open a link in a browser on the Mac and try both side buttons.

If the buttons close Jump or do nothing, open **Mouse compatibility mode** in MacKey and follow the instructions to enable the **MacKey Mouse** input method. Keep your existing default keyboard. This mode switches to a hardware keyboard input method in Jump and the key test. It has no on-screen keyboard.

MacKey uses an Android accessibility service to handle physical key events. It requests neither network access nor permission to retrieve screen content.

## Build / 빌드

JDK 17, Android SDK Platform 35, Android Build Tools 35.0.0, zip and OpenSSL are required. Set `ANDROID_HOME`, add Java and the Android build tools to PATH, then run `bash build.sh`. The APK is created at `build/MacKey.apk`.

A new local signing key is generated on the first build. Keep it private. The key used to sign the distributed APK is excluded. An APK signed with a different key requires removing the existing app before installation.
