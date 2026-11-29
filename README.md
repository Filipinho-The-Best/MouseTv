<img src="app/src/main/res/mipmap-xhdpi/ic_launcher.webp" width="96" alt="MouseTv logo" />

# MouseTv
Protótipo Android TV para converter cliques do mouse em toques nas coordenadas absolutas do evento Android, sem root e sem mapeamento manual.

## Versão 0.1 experimental
Usa uma sobreposição de acessibilidade transparente para capturar o clique, remove a sobreposição temporariamente e injeta um gesto com dispatchGesture. Não usa rede nem lê conteúdo de outros aplicativos. Não suporta arrastar, multitouch ou clique contínuo; a captura pode interferir em outros toques e alguns cliques podem ser perdidos durante a reinjeção. Ainda não testado na TCL Android 12.

## Compilar
GitHub Actions > Build MouseTv APK > execução bem-sucedida > Artifacts > MouseTv-APK. Extraia o ZIP e instale app-debug.apk pelo Bugjaeger.

## Testar
Abra MouseTv, habilite seu serviço em Acessibilidade e clique em Iniciar teste. Abra o aplicativo desejado dentro de 8 segundos. Teste primeiro em uma tela inofensiva. Pressione VOLTAR ou ESC para parar (se recebido pelo serviço); o teste também encerra automaticamente em 2 minutos. É possível desativar o serviço via configurações ou ADB: pm disable-user --user 0 com.mousetv.bridge (reativar com pm enable com.mousetv.bridge).

## Versão 0.2 experimental
Interface rolável para celular, tablet e TV. Teclas físicas configuráveis para toques únicos em posições percentuais da tela. Modo apenas teclado mantém o touchscreen nativo livre. Modo direto mantém a sobreposição da versão 0.1 (intercepta também toques físicos). Mouse USB/Bluetooth depende de suporte do dispositivo. Sem multitouch, joystick contínuo, arraste ou perfis por jogo nesta versão. Não testado em hardware. O serviço captura apenas as teclas configuradas durante a sessão, sem registro de texto ou rede. Confira as regras dos jogos antes de usar.
