# App Academia

Planejador de treinos para Android. A versão 0.2.0 permite selecionar um dia da semana, cadastrar exercícios e reutilizá-los em outras fichas. Os dados ficam no aparelho, em um banco Room.

## Compilar o APK de teste

Abra o projeto no Android Studio com o SDK do Android 16. Instale a plataforma **36.1**, as Build-Tools **36.0.0** e as Platform-Tools pelo SDK Manager. Para compilar pelo terminal, use um JDK compatível com o Gradle 9.3.1 e configure `ANDROID_HOME` com o caminho local do SDK.

```sh
./gradlew assembleDebug lintDebug
```

O primeiro build baixa as dependências do Gradle. O APK de teste fica em `app/build/outputs/apk/debug/app-debug.apk`.

O escopo e o quadro de atividades estão no [repositório de documentação](https://github.com/gzeferin/app-treinamento-doc).
