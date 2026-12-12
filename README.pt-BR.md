<div align="center">

<picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/mwako.png"><img src="docs/media/mwako-light.png" width="440" alt="Mwako"></picture>

Acenda ou apague a lanterna com dois movimentos laterais do pulso.<br>
Sem permissão de internet, sem conta e sem anúncios.

[![Release](https://img.shields.io/github/v/release/flugeru/Mwako?color=ffbe58)](https://github.com/flugeru/Mwako/releases/latest)
[![Licença](https://img.shields.io/github/license/flugeru/Mwako?color=ffbe58)](LICENSE)
[![Página do projeto](https://img.shields.io/badge/website-flugel.dev-ffbe58)](https://flugel.dev/Mwako/)

[English](README.md) · Português (Brasil)

<br>

<img src="docs/media/home-pt.png" width="30%" alt="Tela inicial com o botão da lanterna">
<img src="docs/media/settings-pt.png" width="30%" alt="Configurações">
<img src="docs/media/practice-pt.png" width="30%" alt="Treino de gestos">

</div>

## O que ele faz

O Mwako transforma um movimento do pulso no interruptor da lanterna, sem precisar desbloquear o celular e procurar um botão. O movimento é analisado no próprio aparelho por um pequeno detector escrito em Rust.

- Funciona pelo gesto ou pelo botão da tela inicial.
- Pode continuar detectando enquanto você usa outros aplicativos.
- Dois ou três movimentos por gesto, com sensibilidade ajustável.
- Uma tela de treino que conta os gestos sem acender a luz.
- Interface em 15 idiomas.

## Como usar

1. Ative **Reconhecimento de gestos** na tela inicial. Faça dois movimentos laterais com o pulso para acender ou apagar a luz. Para controlar a lanterna manualmente, toque no botão central.
2. Em **Configurações**, escolha dois ou três movimentos por gesto. Toque em **Calibrar gesto** para ajustar a sensibilidade sem acender a lanterna.
3. Ative **Detectar em segundo plano** para usar o gesto em outros aplicativos. Com a tela apagada, a detecção depende dos sensores e das configurações de bateria do aparelho.

## Baixar

[Versão mais recente](https://github.com/flugeru/Mwako/releases/latest) · [Todas as versões](https://github.com/flugeru/Mwako/releases)

Android 8.0 ou superior.

| Arquivo | Para |
|---|---|
| [`Mwako-universal.apk`](https://github.com/flugeru/Mwako/releases/latest/download/Mwako-universal.apk) | Qualquer celular. Na dúvida, use este |
| [`Mwako-arm64-v8a.apk`](https://github.com/flugeru/Mwako/releases/latest/download/Mwako-arm64-v8a.apk) | A maioria dos aparelhos recentes, arquivo menor |
| [`Mwako-armeabi-v7a.apk`](https://github.com/flugeru/Mwako/releases/latest/download/Mwako-armeabi-v7a.apk) | Aparelhos ARM de 32 bits mais antigos |

Todas as versões usam a mesma chave de assinatura e instalam por cima da anterior. Se você tem uma compilação de teste antiga, desinstale-a uma vez.

## Privacidade

O Mwako não pede permissão de internet, não exige conta e não exibe anúncios. O movimento é analisado no próprio celular. Consulte a [política de privacidade](docs/legal/privacidade.html) e os [termos](docs/legal/termos.html).

## Compilar o aplicativo

Requisitos: JDK 17 ou superior, Android SDK 36 com NDK 27.0.12077973, Gradle 8.13, Rust com os quatro alvos Android e PowerShell.

Na raiz do projeto, execute `scripts/build-native.ps1` e depois `gradle :android:assembleDebug`. Para testar o reconhecimento separadamente, execute `cargo test --manifest-path engine/Cargo.toml`.

## Licença

[GPL-3.0](LICENSE). A fonte Google Sans e os ícones Material Symbols mantêm [suas próprias licenças](android/src/main/assets/licenses).
