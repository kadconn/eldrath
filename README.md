# Eldrath: Crônicas Medievais  (Fabric 1.21.1)

Mod de RPG medieval 100% original: ficha de personagem, raças, classes, subclasses, atributos, habilidades,
11 mobs com mecânicas próprias (incluindo um chefe de 3 fases), 8 estruturas com loot, armas/armaduras/relíquias com
modelos 3D, sons procedurais próprios e muito mais.

## COMO COMPILAR (gerar o .jar)
Requisitos: **JDK 21**. Escolha UMA opção:

**A) Linha de comando (Windows/Linux/Mac)**
1. Instale o JDK 21 (ex.: Temurin) e o Gradle 8.10+ (https://gradle.org/install).
2. Nesta pasta rode:  `gradle build`
3. O mod fica em `build/libs/eldrath-1.0.0.jar` (NÃO use o `-sources.jar`).
   (Dica: rode `gradle wrapper` uma vez para gerar o `gradlew` e depois use `./gradlew build`.)

**B) IntelliJ IDEA**: File > Open > escolha esta pasta (importa como Gradle). Aguarde o import e rode a tarefa `build`
(ou `runClient` para jogar direto no ambiente de desenvolvimento).

**C) GitHub (sem instalar nada)**: crie um repositório, envie esta pasta, abra a aba *Actions* → workflow `build`;
ao terminar, baixe o artefato `eldrath-mod` (contém o .jar).

## COMO INSTALAR
- Minecraft **1.21.1**, Fabric Loader ≥ 0.16, **Fabric API** (para 1.21.1) e Java 21.
- Coloque `eldrath-1.0.0.jar` e o Fabric API na pasta `mods`.
- Se o Gradle reclamar da versão do Fabric API, edite `fabric_version` em `gradle.properties`
  (qualquer versão `0.1xx.x+1.21.1` serve).

## COMO JOGAR
- Ao entrar no mundo abre a **Criação de Personagem** (nome, raça, classe, atributos). Não dá para fechar com ESC.
- **P** = Perfil (atributos, habilidades, classe/raça/subclasse) · **Z / X / C** = habilidades 1 / 2 / 3 (configurável).
- Nível 1-50, +3 pontos por nível. Nível 3 e 5 liberam habilidades; **nível 10** libera a **subclasse**.
- Relíquias (anéis/amuletos) funcionam na **mão secundária**. Cajados gastam mana. Armas têm habilidade com botão direito.
- Comandos (OP): `/eldrath reset | level <n> | xp <n> | points <n> | info`.

## CONTEÚDO
- **5 raças**, **4 classes**, **8 subclasses**, 6 atributos, 20 habilidades ativas, HUD com mana/XP/recargas.
- **11 mobs**: Cavaleiro Caído, Goblin Ladrão, Orc Brutamontes, Lobo Gélido, Mago Corrompido, Bandido Lançador,
  Golem Rúnico, Espectro, Cultista das Sombras, Gárgula e o chefe **Valdrik, o Rei Amaldiçoado**.
- **8 estruturas**: Forte Arruinado, Covil de Goblins, Acampamento Orc, Torre do Mago, Santuário Rúnico,
  Altar dos Cultistas, Capela das Gárgulas e a **Cripta do Rei Amaldiçoado** (arena do chefe).
- 62 itens (todos com modelo 3D), 5 blocos (minério de Mithril gerado no mundo), 100 sons originais.
- Ovos de spawn de todos os mobs na aba criativa "Eldrath".

## Dicas rápidas de combate
- Cavaleiro: escudo bloqueia 75% pela frente → use **machado** (quebra o escudo) ou ataque por trás.
- Goblin: rouba item! Mate antes que fuja para recuperar.
- Golem: só leva dano total quando o núcleo brilha; picaretas causam +50%.
- Espectro: fica etéreo (imune a golpes) → use magia/fogo/Luz Sagrada.
- Cultista: cura os aliados; mate-o primeiro.
- Gárgula: finge ser estátua até você chegar perto.
- Valdrik: em 66% e 33% fica invulnerável invocando servos (mate todos). Pule a Onda Sombria; fuja dos círculos da Chuva de Almas.

Gerado com scripts em Python (texturas, modelos, sons, estruturas) + código Java próprio. Licença MIT.
