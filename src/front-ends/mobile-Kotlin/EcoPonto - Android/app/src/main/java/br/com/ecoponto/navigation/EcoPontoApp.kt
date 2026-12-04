package br.com.ecoponto.navigation

// Define a localização deste arquivo dentro da estrutura de pacotes do aplicativo.

// Controla a tela selecionada e os diálogos principais do aplicativo.

// Conceitos usados neste arquivo:
// @Composable marca uma função de interface: ela descreve elementos visuais e pode chamar outros composables.
// remember conserva um valor entre recomposições enquanto o elemento permanece na composição.
// mutableStateOf cria um estado observável; quando seu valor muda, o Compose atualiza as partes da interface que dependem dele.
// by usa os operadores getValue e setValue para acessar o estado como se fosse uma variável comum.
// Modifier encadeia configurações visuais e de interação, como tamanho, alinhamento, espaçamento, fundo e clique.
// dp representa uma unidade de tamanho independente da densidade da tela; sp é usada principalmente para tamanhos de texto.
// Uma lambda { } é uma função passada como valor; aqui ela representa conteúdo visual ou uma ação executada depois.

// Importa bibliotecas e componentes usados neste arquivo.
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.com.ecoponto.data.*
import br.com.ecoponto.models.*
import br.com.ecoponto.screens.auth.*
import br.com.ecoponto.screens.home.*
import br.com.ecoponto.screens.map.*
import br.com.ecoponto.screens.profile.*
import br.com.ecoponto.screens.reports.*
import br.com.ecoponto.theme.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// No Jetpack Compose, Modifier configura como um elemento ocupa espaço, recebe cliques e é desenhado.
// Parâmetros entre parênteses permitem que a tela receba dados e ações de outros componentes.
// Lambdas entre chaves { } representam ações ou conteúdo que será executado/mostrado pelo componente.

private enum class AuthScreen { LOGIN, REGISTER, RECOVER }

// @Composable identifica uma função que descreve parte da interface usando Jetpack Compose.
@Composable
// Componente principal que mantém a aba selecionada, os dados temporários de denúncias e os diálogos, além de montar a navegação inferior.
fun EcoPontoApp() {
    // Cliente da API e sessão (token JWT guardado no aparelho).
    val context = LocalContext.current
    val session = remember { SessionStore(context) }
    val api = remember { EcoApi(session) }
    val scope = rememberCoroutineScope()

    var authScreen by remember { mutableStateOf(AuthScreen.LOGIN) }
    var isAuthenticated by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var authLoading by remember { mutableStateOf(false) }
    // true enquanto confirmamos na API o token que já estava salvo.
    var checkingSession by remember { mutableStateOf(session.token != null) }

    var reports by remember { mutableStateOf<List<DemoReport>>(emptyList()) }
    var notice by remember { mutableStateOf<String?>(null) }
    var creatingReport by remember { mutableStateOf(false) }

    fun endSession() {
        api.sair()
        reports = emptyList()
        userName = ""
        userEmail = ""
        authMessage = null
        authScreen = AuthScreen.LOGIN
        isAuthenticated = false
    }

    // Trata erros da API; 401 significa sessão expirada.
    fun handleError(e: ApiException, onMessage: (String) -> Unit) {
        if (e.status == 401 && isAuthenticated) {
            endSession()
            authMessage = "Sua sessão expirou. Entre novamente."
        } else {
            onMessage(e.message ?: "Erro inesperado.")
        }
    }

    // Restaura a sessão salva ao abrir o app.
    LaunchedEffect(Unit) {
        if (session.token == null) return@LaunchedEffect
        try {
            val user = api.usuarioAtual()
            userName = user.nome
            userEmail = user.email
            isAuthenticated = true
        } catch (e: ApiException) {
            // token inválido/expirado: volta para o login. Sem rede: mantém o token para a próxima tentativa.
            if (e.status == 401) api.sair()
        } finally {
            checkingSession = false
        }
    }

    // Enquanto confirma o token, não pisca a tela de login (a splash cobre este intervalo).
    if (checkingSession) return

    // Antes de acessar as abas principais, o usuário precisa entrar ou criar uma conta.
    if (!isAuthenticated) {
        when (authScreen) {
            AuthScreen.LOGIN -> LoginScreen(
                onLogin = { email, password ->
                    if (email.isBlank() || password.isBlank()) {
                        authMessage = "Informe e-mail e senha."
                    } else if (!authLoading) {
                        authLoading = true
                        authMessage = null
                        scope.launch {
                            try {
                                val user = api.login(email, password)
                                userName = user.nome
                                userEmail = user.email
                                isAuthenticated = true
                            } catch (e: ApiException) {
                                authMessage = if (e.status == 401) "E-mail ou senha incorretos." else e.message
                            } finally {
                                authLoading = false
                            }
                        }
                    }
                },
                onRegisterClick = {
                    authMessage = null
                    authScreen = AuthScreen.REGISTER
                },
                onRecoverClick = {
                    authMessage = null
                    authScreen = AuthScreen.RECOVER
                },
                message = authMessage,
                loading = authLoading
            )
            AuthScreen.REGISTER -> RegisterScreen(
                onRegister = { name, email, password, confirmPassword ->
                    val error = when {
                        name.isBlank() -> "Informe seu nome."
                        !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Informe um e-mail válido."
                        password.length < 8 -> "A senha deve ter pelo menos 8 caracteres."
                        password != confirmPassword -> "As senhas não coincidem."
                        else -> null
                    }
                    if (error != null) {
                        authMessage = error
                    } else if (!authLoading) {
                        authLoading = true
                        authMessage = null
                        scope.launch {
                            try {
                                api.cadastrar(name, email, password)
                                authScreen = AuthScreen.LOGIN
                                authMessage = "Cadastro concluído. Agora entre com seus dados."
                            } catch (e: ApiException) {
                                authMessage = e.message
                            } finally {
                                authLoading = false
                            }
                        }
                    }
                },
                onLoginClick = {
                    authMessage = null
                    authScreen = AuthScreen.LOGIN
                },
                message = authMessage,
                loading = authLoading
            )
            AuthScreen.RECOVER -> RecoverPasswordScreen(
                onSubmit = { email ->
                    authMessage = if (android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        "A recuperação de senha ainda não está disponível. Procure a administração."
                    } else {
                        "Informe um e-mail válido."
                    }
                },
                onBackClick = {
                    authMessage = null
                    authScreen = AuthScreen.LOGIN
                },
                message = authMessage
            )
        }
        return
    }

    // Estado da interface: selectedTab guarda um valor que pode mudar durante o uso da tela.
    // remember mantém esse estado durante as recomposições; mutableStateOf avisa o Compose quando ele muda.
    // by permite ler e atualizar o estado diretamente pela variável.
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    // Estado da interface: showCreateReport guarda um valor que pode mudar durante o uso da tela.
    // remember mantém esse estado durante as recomposições; mutableStateOf avisa o Compose quando ele muda.
    // by permite ler e atualizar o estado diretamente pela variável.
    var showCreateReport by remember { mutableStateOf(false) }
    // Estado da interface: selectedReport guarda uma informação que pode mudar durante a interação.
    // remember preserva o valor durante recomposições e mutableStateOf notifica o Compose quando ele é alterado.
    // by permite ler e atualizar esse estado diretamente pela variável.
    var selectedReport by remember { mutableStateOf<DemoReport?>(null) }

    // Carrega as denúncias do usuário ao entrar e sempre que ele abre Início ou Denúncias.
    LaunchedEffect(selectedTab) {
        if (selectedTab == AppTab.HOME || selectedTab == AppTab.REPORTS) {
            try {
                reports = api.minhasDenuncias()
            } catch (e: ApiException) {
                handleError(e) { notice = "Não foi possível carregar suas denúncias: $it" }
            }
        }
    }

    // A tela principal aparece gradualmente depois que o login é concluído.
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(durationMillis = 900))
    ) {
    // Scaffold organiza a estrutura visual da tela, incluindo a barra inferior e o conteúdo principal.
    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = TextPrimary
            ) {
                // Percorre todas as abas definidas em AppTab para criar os itens do menu.
                AppTab.values().forEach { tab ->
                    // Escolhe um valor de acordo com a condição correspondente.
                    val icon = when (tab) {
                        AppTab.HOME -> Icons.Default.Home
                        AppTab.MAP -> Icons.Default.Map
                        AppTab.REPORTS -> Icons.Default.ReportProblem
                        AppTab.PROFILE -> Icons.Default.Person
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrightGreen,
                            indicatorColor = Color(0xFF1A4B30),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            // Define qual tela será montada conforme a aba atualmente selecionada.
            // Exibe somente a tela correspondente à aba selecionada.
            when (selectedTab) {
                AppTab.HOME -> HomePage(
                    userName = userName.substringBefore(" ").ifBlank { userName },
                    reports = reports,
                    onOpenMap = { selectedTab = AppTab.MAP },
                    onOpenReports = { selectedTab = AppTab.REPORTS },
                    onOpenProfile = { selectedTab = AppTab.PROFILE },
                    onSelectReport = { selectedReport = it },
                    onNotificationClick = { notice = "Você não tem novas notificações." }
                )
                AppTab.MAP -> MapPage()
                AppTab.REPORTS -> ReportsPage(
                    reports = reports,
                    onCreate = { showCreateReport = true },
                    onSelectReport = { selectedReport = it }
                )
                AppTab.PROFILE -> ProfilePage(
                    userName = userName,
                    userEmail = userEmail,
                    onAction = { notice = it },
                    onLogout = { endSession() }
                )
            }
        }
    }
    }

    // O formulário só é montado enquanto o estado showCreateReport estiver ativo.
    if (showCreateReport) {
        CreateReportDialog(
            onDismiss = { showCreateReport = false },
            onCreate = { title, description, category, address ->
                if (!creatingReport) {
                    creatingReport = true
                    scope.launch {
                        try {
                            val created = api.criarDenuncia(
                                title,
                                description,
                                category,
                                address.ifBlank { "Local não informado" }
                            )
                            reports = listOf(created) + reports
                            showCreateReport = false
                            selectedTab = AppTab.REPORTS
                            notice = "Denúncia enviada com sucesso."
                        } catch (e: ApiException) {
                            handleError(e) { notice = it }
                        } finally {
                            creatingReport = false
                        }
                    }
                }
            }
        )
    }

    // let executa o bloco apenas quando existe uma denúncia selecionada.
    selectedReport?.let { report ->
        ReportDetailsDialog(report = report, onDismiss = { selectedReport = null })
    }

    // Exibe um aviso somente quando a variável notice contém uma mensagem.
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text("EcoPonto", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(message, color = TextSecondary) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("Entendi", color = BrightGreen) } },
            containerColor = CardDark
        )
    }
}
