# Mwako

Lanterna Android que responde a dois movimentos laterais do pulso. O reconhecimento acontece no aparelho e dispensa conexão com a internet. A interface AMOLED permite alternar a luz manualmente, escolher dois ou três movimentos e calibrar a sensibilidade.

**Versão:** 1.0.5 · **Pacote Android:** `com.flugel.mwako` · **Desenvolvedor:** Flügel

## Organização

| Pasta | Finalidade |
| --- | --- |
| `android/` | Aplicativo, interface, idiomas, serviço de sensores e controle da lanterna. |
| `engine/` | Reconhecimento de gestos em Rust e integração com o Android. |
| `replay/` | Reprodução local de gravações para avaliar o reconhecimento. |
| `scripts/` | Compilação da biblioteca nativa para as quatro arquiteturas Android. |

## Desenvolvimento

Na raiz do projeto, execute `scripts/build-native.ps1` e depois `gradle :android:assembleDebug`. Para testar o reconhecimento separadamente, use `cargo test --manifest-path engine/Cargo.toml`.

[Site do Mwako](https://flugel.dev/Mwako)