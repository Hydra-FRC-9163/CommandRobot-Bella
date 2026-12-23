# CommandRobot

Software do robô FRC desenvolvido em Java com WPILib e arquitetura baseada no Command-based framework. O projeto reúne o controle do trem de força, braço, garra e sensores, além de uma rotina autônoma simples baseada na leitura de um encoder.

> O código contém parâmetros de hardware e controle que precisam ser conferidos no robô físico. Antes de habilitar os mecanismos, valide IDs CAN, portas DIO, sentido dos motores, calibração dos sensores, limites mecânicos e constantes de controle.

## Visão geral

```text
Joystick (USB 0)
      │
      ▼
 RobotContainer
      │
      ├── Locomocao ─────────── DriveTrainSubsystem
      │       │
      │       ├── InfraVermelho
      │       └── EncoderSubsystem
      │
      ├── Braco ─────────────── ArmSubsystem
      │
      └── Garra ─────────────── GarraSubsystem

Autos ──────────────────────── DriveTrainSubsystem
  └─────────────────────────── EncoderSubsystem
```

| **Camada** | **Responsabilidade** |
|---|---|
| `src/main/java/frc/robot` | Inicialização do robô, configuração dos subsistemas e constantes. |
| `commands` | Comandos de locomoção, braço, garra e rotina autônoma. |
| `subsystems` | Controle dos motores, encoder e sensor infravermelho. |
| `vendordeps` | Dependências de fornecedores utilizadas pelo projeto. |
| `src/main/deploy` | Arquivos destinados à pasta de deploy do roboRIO. |

## Requisitos

- WPILib 2026.
- JDK 17.
- Gradle Wrapper incluído no repositório.
- VS Code com a extensão WPILib (recomendado para desenvolvimento, simulação e deploy).
- Bibliotecas de fornecedores declaradas em `vendordeps/`, incluindo REVLib, Phoenix 5/6, PathPlanner, AdvantageKit, ReduxLib, ThriftyLib, Maple Sim, YAGSL e WPILib New Commands.

As dependências de fornecedores são declaradas no projeto, mas nem todas necessariamente são utilizadas diretamente pelas classes atuais.

## Como executar

### Compilar o código

No PowerShell, a partir da raiz do repositório:

```powershell
.\gradlew.bat build
```

No Linux ou macOS:

```bash
./gradlew build
```

### Simulação

O projeto contém configuração de simulação do WPILib. Pelo terminal, tente executar:

```powershell
.\gradlew.bat simulateJava
```

A disponibilidade da simulação depende das bibliotecas nativas e da configuração do ambiente WPILib instalado.

### Deploy para o roboRIO

Com o ambiente WPILib configurado e o número da equipe definido, o código pode ser enviado ao roboRIO pela tarefa de deploy do GradleRIO:

```powershell
.\gradlew.bat deploy
```

Também é possível realizar o deploy pelas ferramentas do VS Code/WPILib.

## Estrutura do robô

### Ciclo principal

- `Main` inicia o robô por meio de `RobotBase.startRobot(Robot::new)`.
- `Robot` estende `TimedRobot` e cria o `RobotContainer`.
- `robotPeriodic()` executa o `CommandScheduler`, responsável por agendar e executar os comandos.
- `autonomousInit()` solicita o comando autônomo ao `RobotContainer` e o agenda quando disponível.
- `teleopInit()` cancela o comando autônomo, caso exista.
- `testInit()` cancela todos os comandos ativos.

### RobotContainer

O `RobotContainer` centraliza a criação e a associação dos comandos e subsistemas.

| **Objeto** | **Responsabilidade** |
|---|---|
| `fred` | Joystick conectado à porta USB 0. |
| `driveTrain` | Subsistema do trem de força. |
| `infraVermelho` | Leitura do sensor infravermelho. |
| `encoder` | Leitura e reinicialização do encoder. |
| `locomocao` | Comando padrão do trem de força. |
| `garra` / `garrinha` | Subsistema e comando da garra. |
| `braco` / `bracinho` | Subsistema e comando do braço. |

Os comandos `Locomocao`, `Braco` e `Garra` são definidos como comandos padrão de seus respectivos subsistemas.

### Subsistemas e hardware configurados

| **Sistema** | **Implementação** | **Hardware/configuração encontrada no código** |
|---|---|---|
| Trem de força | `DriveTrainSubsystem` | Quatro motores Spark MAX com IDs CAN 1, 2, 3 e 4. Os motores dianteiros/traseiros são organizados em dois grupos seguidores. |
| Braço | `ArmSubsystem` | Spark MAX brushless no CAN 15, encoder integrado, controle PID e alimentação antecipada (feedforward). |
| Garra | `GarraSubsystem` | Spark MAX brushless no CAN 14, limite de corrente configurado em 20 A. |
| Encoder | `EncoderSubsystem` | Encoder nas portas DIO 1 e 2, com decodificação `k4X`. |
| Sensor infravermelho | `InfraVermelho` | Entrada digital DIO 0, com debounce de 0,1 segundo. |

Os motores do trem de força são configurados em modo `Brake`. O código configura inversão no motor líder do lado esquerdo e utiliza os motores restantes como seguidores.

Os IDs CAN, portas DIO, inversões e parâmetros de controle estão principalmente em `Constants.java` e nas classes de cada subsistema. Confirme a correspondência com a montagem física antes de utilizar o robô.

## Comandos e controles

O projeto utiliza um joystick conectado à porta USB 0. O código lê eixos, botões e POV diretamente pela classe `Joystick` do WPILib.

### Locomoção

O comando `Locomocao` é o comando padrão do `DriveTrainSubsystem`.

- Lê os dois analógicos do joystick.
- Calcula a intensidade dos movimentos a partir dos eixos.
- Aplica uma zona morta (`deadzone`) de 0,04.
- Também permite movimentação pelo POV (direcional).
- Publica informações de movimento no `SmartDashboard`.
- Utiliza o sensor infravermelho para bloquear o movimento quando detecta uma parede e a velocidade média calculada é positiva.

#### Botões de velocidade

| **Botão** | **Escala configurada** |
|---|---:|
| 1 | 25% |
| 2 | 50% |
| 3 | 75% |
| 4 | 100% |

Esses valores são atribuídos à variável `velBotao` e utilizados para escalar as velocidades calculadas a partir dos analógicos e do POV.

#### Eixos analógicos e POV

| **Entrada** | **Leitura no código** |
|---|---|
| Analógico esquerdo | Eixos 0 e 1. |
| Analógico direito | Eixos 4 e 5. |
| POV | Direções em intervalos de 45 graus. |

O código consulta os dois analógicos e utiliza o primeiro que ultrapassar a zona morta. Se nenhum deles estiver ativo, verifica o POV.

### Braço

O comando `Braco` controla o `ArmSubsystem` por meio dos gatilhos e botões do joystick.

| **Entrada** | **Função** |
|---|---|
| Gatilho no eixo 2 | Movimento manual do braço em um sentido, com escala de 0,6. |
| Gatilho no eixo 3 | Movimento manual no sentido oposto, com escala de 0,3. |
| Botão 9 | Define a posição-alvo de 30 rotações. |
| Botão 10 | Define a posição-alvo de 0 rotações. |

O subsistema utiliza:

- Encoder integrado ao motor para obter a posição.
- Controlador PID para alcançar a posição-alvo.
- `ArmFeedforward` para compensação.
- Limites de posição configurados entre 0 e 50 rotações.
- Modo manual enquanto há entrada de movimento pelos gatilhos.

Os valores de PID, feedforward, tolerância e limites estão em `Constants.java` e devem ser calibrados para o mecanismo real.

### Garra

O comando `Garra` lê os botões laterais do joystick e controla o motor da garra.

| **Entrada** | **Função** |
|---|---|
| Botão 5 | Aciona a garra em um sentido. |
| Botão 6 | Aciona a garra no sentido oposto. |
| Nenhum dos dois | Define a velocidade da garra como zero. |

A velocidade calculada é multiplicada por 0,6 antes de ser enviada ao motor.

### POV (direcional)

O método `POV()` da classe `Calculo` converte as direções do controle em velocidades para os lados esquerdo e direito do trem de força. As direções consideradas são 0°, 45°, 90°, 135°, 180°, 225°, 270° e 315°.

## Autônomo

O ponto de entrada da rotina autônoma é `RobotContainer.getAutonomousCommand()`, que atualmente retorna uma instância de `Autos`.

A rotina implementada:

1. Reinicializa o encoder no início do comando.
2. Lê a distância registrada pelo encoder.
3. Enquanto a distância for menor ou igual ao alvo configurado, envia velocidade 0,5 para os dois lados do trem de força.
4. Ao atingir ou ultrapassar a distância-alvo, interrompe o movimento.
5. Finaliza quando a leitura do encoder é maior ou igual ao alvo.

A distância-alvo está definida em `Constants.SensorConstants.distanciaAlvo`, atualmente com valor 4,0.

> A unidade efetiva da distância depende da configuração do encoder e da interpretação mecânica da medição. Verifique a calibração de `setDistancePerPulse()` e a distância real percorrida antes de testar a rotina no robô.

## Sensores e telemetria

### Encoder

O `EncoderSubsystem` utiliza as portas DIO 1 e 2, com decodificação `k4X`. A distância por pulso é configurada como:

```java
encoder.setDistancePerPulse(360.0 / 8192.0);
```

O subsistema disponibiliza métodos para reiniciar a contagem (`resetEncoder()`) e consultar a distância (`pegarDistancia()`).

### Sensor infravermelho

O `InfraVermelho` utiliza a entrada digital DIO 0. A leitura passa por um `Debouncer` configurado com 0,1 segundo e é disponibilizada por `temParede()`.

O comando de locomoção utiliza esse estado para impedir o movimento quando a condição de parede é detectada e a velocidade média calculada é positiva.

### SmartDashboard

O comando `Locomocao` publica informações para acompanhamento durante os testes:

| **Chave** | **Informação** |
|---|---|
| `Botao A` a `Botao D` | Estado de botões lidos pelo comando. |
| `Movimento do braco` | Velocidade calculada para o braço. |
| `Movimento da garra` | Velocidade calculada para a garra. |
| `Velocidade botao` | Escala de velocidade selecionada. |
| `Vel do motor direito` | Velocidade calculada para o lado direito. |
| `Vel do motor esquerdo` | Velocidade calculada para o lado esquerdo. |
| `POV` | Ângulo lido do direcional. |
| `Encoder` | Distância registrada pelo encoder. |

O `ArmSubsystem` também publica a posição atual do braço, o estado de chegada ao alvo e a posição-alvo. O subsistema infravermelho publica a leitura digital e o estado de detecção de parede.

## Constantes e configurações

As principais configurações ficam em `src/main/java/frc/robot/Constants.java`.

| **Grupo** | **Parâmetros** |
|---|---|
| `OperatorConstants` | Zona morta e portas USB do joystick. |
| `MotorConstants` | IDs CAN dos motores do trem de força, garra e braço. |
| `SensorConstants` | Canais do encoder, entrada digital, debounce e distância-alvo. |
| `armConstants` | Ganhos PID, feedforward, tolerância, posições e limites do braço. |

Altere esses parâmetros somente após conferir o hardware e validar os efeitos da mudança em simulação ou em condições controladas.

## Simulação e testes

O projeto inclui a configuração padrão de simulação do WPILib no `build.gradle`, além de dependências de bibliotecas de fornecedores.

Antes de testar no robô:

1. Compile o projeto e resolva eventuais erros de dependência.
2. Confira os IDs CAN e as portas DIO.
3. Verifique o sentido de rotação de cada motor.
4. Confirme a leitura e a escala do encoder.
5. Valide a resposta do sensor infravermelho.
6. Teste braço e garra com os mecanismos em condição segura.
7. Faça os primeiros testes de locomoção em baixa velocidade e com área livre.

## Convenções para mudanças

1. Centralize valores de hardware e controle em `Constants.java` sempre que apropriado.
2. Mantenha a separação entre comandos (`commands`) e subsistemas (`subsystems`).
3. Ao criar um novo comando, declare os requisitos dos subsistemas com `addRequirements()`.
4. Ao alterar a lógica de locomoção, confira também os cálculos da classe `Calculo`.
5. Ao modificar o encoder, revise a escala de distância e a rotina `Autos`.
6. Teste mudanças primeiro em simulação, quando aplicável, e depois em condições seguras no robô físico.

## Observações sobre a estrutura do repositório

O ZIP também contém uma cópia de parte da árvore de código dentro de `src/main/src/main/`. A estrutura principal configurada pelo Gradle é `src/main/java/` e `src/main/deploy/`. Verifique se a pasta duplicada é intencional antes de utilizá-la como fonte de código ou removê-la.

