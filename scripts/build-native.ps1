$ErrorActionPreference = 'Stop'
$sdk = $env:ANDROID_HOME
if (!$sdk) { $sdk = "$env:LOCALAPPDATA/Android/Sdk" }
$linux = $IsLinux
$hostTag, $ext = if ($linux) { 'linux-x86_64', '' } else { 'windows-x86_64', '.cmd' }
$bin = "$sdk/ndk/27.0.12077973/toolchains/llvm/prebuilt/$hostTag/bin"
$env:PATH = "$HOME/.cargo/bin$([IO.Path]::PathSeparator)$env:PATH"
Push-Location "$PSScriptRoot/../engine"
try {
 foreach ($row in @('aarch64-linux-android,arm64-v8a,aarch64-linux-android','armv7-linux-androideabi,armeabi-v7a,armv7a-linux-androideabi','i686-linux-android,x86,i686-linux-android','x86_64-linux-android,x86_64,x86_64-linux-android')) {
  $target,$abi,$prefix = $row.Split(',')
  Set-Item "env:CARGO_TARGET_$($target.ToUpper().Replace('-','_'))_LINKER" "$bin/${prefix}26-clang$ext"
  $env:RUSTFLAGS='-C link-arg=-Wl,-z,max-page-size=16384'
  cargo build --locked --release --target $target
  if ($LASTEXITCODE) { throw "Falha: $abi" }
  $out = "$PSScriptRoot/../android/src/main/jniLibs/$abi"
  New-Item -ItemType Directory -Force $out | Out-Null
  Copy-Item "target/$target/release/libmwako.so" $out -Force
 }
} finally { Pop-Location }
