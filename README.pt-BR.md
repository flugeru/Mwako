<h1 align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/mwako.png"><img src="docs/media/mwako-light.png" width="720" alt="Mwako"></picture></h1>

<p align="center">Acenda ou apague a lanterna com dois movimentos laterais do pulso.</p>
<p align="center"><img src="https://img.shields.io/badge/Android-8.0%2B-ffbe58" alt="Android 8.0+"> · <a href="README.md">English</a> · <strong>Português (Brasil)</strong></p>
<p align="center"><strong><a href="https://github.com/flugeru/Mwako/archive/refs/heads/main.zip">Baixar código-fonte (.zip)</a></strong></p>

<p align="center">
<a href="docs/media/home-pt.png"><img src="docs/media/home-pt.png" width="32%" alt="Tela inicial"></a>
<a href="docs/media/settings-pt.png"><img src="docs/media/settings-pt.png" width="32%" alt="Configurações"></a>
<a href="docs/media/practice-pt.png"><img src="docs/media/practice-pt.png" width="32%" alt="Treino de gestos"></a>
</p>

## Como usar

1. Ative **Reconhecimento de gestos** na tela inicial. Faça dois movimentos laterais com o pulso para acender ou apagar a luz. Para controlar a lanterna manualmente, toque no botão central.
2. Em **Configurações**, escolha dois ou três movimentos por gesto. Toque em **Calibrar gesto** para ajustar a sensibilidade sem acender a lanterna.
3. Ative **Detectar em segundo plano** para usar o gesto em outros aplicativos. Com a tela apagada, a detecção depende dos sensores e das configurações de bateria do aparelho.

## Baixar

O workflow **APK** na [aba Actions](https://github.com/flugeru/Mwako/actions/workflows/apk.yml) compila a versão mais recente. Abra a última execução bem-sucedida e baixe `mwako-apk`; o `universal` serve em qualquer celular, o `arm64-v8a` é menor e atende a maioria dos aparelhos recentes. Todas usam a mesma chave de assinatura, então as versões novas instalam por cima. Se você tem uma compilação de teste antiga, desinstale-a uma vez.

## Privacidade

O Mwako não pede permissão de internet, não exige conta e não exibe anúncios. O movimento é analisado no próprio celular. Consulte a [política de privacidade](docs/legal/privacidade.html) e os [termos](docs/legal/termos.html).

## Compilar o aplicativo

Requisitos: JDK 17 ou superior, Android SDK 36 com NDK 27.0.12077973, Gradle 8.13, Rust com os quatro alvos Android e PowerShell.

Na raiz do projeto, execute `scripts/build-native.ps1` e depois `gradle :android:assembleDebug`. Para testar o reconhecimento separadamente, execute `cargo test --manifest-path engine/Cargo.toml`.
