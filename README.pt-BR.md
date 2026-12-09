# Mwako

[English](README.md) · **Português (Brasil)**

![Mwako · Flügel / Android](docs/media/mwako-pt.png)

Dois movimentos laterais do pulso acendem a lanterna. Repita o gesto para apagá-la. O Mwako reconhece o movimento no próprio aparelho, sem conta ou conexão com a internet.

**Android 8.0 ou superior** · **Versão 1.0.5** · Desenvolvido por **Flügel** · [Site oficial](https://flugel.dev/Mwako)

**Capturas do aplicativo:** [Tela inicial](docs/media/home-pt.png) · [Configurações](docs/media/settings-pt.png) · [Treino de gestos](docs/media/practice-pt.png)

## Como usar

1. Na tela inicial, ative **Reconhecimento de gestos**. O botão da lanterna também permite controlar a luz manualmente e mostra o estado informado pelo Android.
2. Em **Configurações → Calibrar gesto**, experimente o movimento sem acender a luz. Ajuste a sensibilidade até que cada sequência seja reconhecida uma vez.
3. Para usar o gesto em outros aplicativos, habilite a detecção em segundo plano. Com a tela apagada, a resposta depende dos sensores e das restrições de bateria do aparelho.

## Organização

| Pasta | Finalidade |
| --- | --- |
| [android/](android/) | Interface em português e outros 14 idiomas, leitura de sensores e controle da lanterna. |
| [engine/](engine/) | Motor Rust que identifica as mudanças de direção do pulso. |
| [replay/](replay/) | Utilitário que reproduz uma gravação de sensores no mesmo motor usado pelo aplicativo. |
| [scripts/](scripts/) | Compilação da biblioteca nativa para ARM e x86, em 32 e 64 bits. |

## Desenvolvimento

Na raiz do projeto, execute `scripts/build-native.ps1` e depois `gradle :android:assembleDebug`. Para testar o reconhecimento separadamente, use `cargo test --manifest-path engine/Cargo.toml`.

O identificador do aplicativo é `com.flugel.mwako`. Gravações de diagnóstico são opcionais, ficam no aparelho e só são exportadas por iniciativa do usuário.
