# Running the PICO Emulator in GitHub Actions

We do not have a PICO headset or a Windows PC with a GPU at hand, so we tried to run the PICO Emulator on a GitHub-hosted Windows runner (`.github/workflows/emulator.yml`, manual run). This page records what works and where it stops, so others do not repeat the same steps.

## What works

- **Host.** PICO Emulator builds exist only for Windows x64 and macOS on Apple silicon. On Linux, `pico-cli` reports the platform as unsupported. `macos-15-intel` runners get "No versions available". `windows-latest` works: the 2.8 GB bundle installs in about two minutes and WHPX acceleration is usable.
- **pico-cli 1.0.0 quirks.** `PICO_HOME` must be set. `emulator create` records bundle 6.3.0 but installs 6.3.1, so `emulator start` refuses ("No installed version matches"). Starting `$PICO_HOME/6.3/emulator/emulator.exe -avd <name>` directly with `ANDROID_SDK_ROOT=$PICO_HOME` works.
- **AVD config.** The system image unpacks one folder deeper than the AVD expects. Set `image.sysdir.0=system-images/system-images/` in the AVD `config.ini`, otherwise the emulator shows "Kernel file missing".
- **ABI.** The emulator image is x86_64, so the APK needs `abiFilters` for `x86_64` next to `arm64-v8a`.
- **Graphics libraries.** The PICO bundle ships without SwiftShader and `vulkan-1.dll`. Copying them from the runner's stock Android Emulator (`$ANDROID_HOME/emulator/lib64`) into `lib64` and `qemu/windows-x86_64/lib64` gets PICO OS to boot. The Vulkan driver has to be registered in `HKLM\SOFTWARE\Khronos\Vulkan\Drivers`; the elevated process ignores `VK_ICD_FILENAMES`.
- **Result.** PICO OS boots, `adb` sees `swan_oversea_x86_64`, and `adb install` of our APK returns `Success`.

## Where it stops

The PICO shell (system UI, world space, launcher) restarts in a loop, so the system never launches our activity ("activity is being kept for the user").

- `-gpu host` needs a real GPU. `-gpu guest` is not supported by the image.
- SwiftShader Vulkan caps sampler objects at 16, and the PICO spatial runtime asks for 19.
- lavapipe (Mesa) passes that check, but the runtime's shader compilation fails (`Could not compile material gaussianRender`, MaterialJIT).

**Conclusion:** the PICO Emulator needs real GPU hardware: a Windows PC with a GPU or a Mac with Apple silicon. Hosted CI runners without a GPU can install the APK but cannot show the app. The next test is on a GPU machine or a headset.
