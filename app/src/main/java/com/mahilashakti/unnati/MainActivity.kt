package com.mahilashakti.unnati

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.mahilashakti.unnati.data.GroupConfig
import com.mahilashakti.unnati.data.Loan
import com.mahilashakti.unnati.data.Member
import com.mahilashakti.unnati.data.SavingsStatus
import com.mahilashakti.unnati.data.outstanding
import com.mahilashakti.unnati.data.status
import com.mahilashakti.unnati.data.totalRepayable
import com.mahilashakti.unnati.ui.UnnatiViewModel
import com.mahilashakti.unnati.ui.theme.UnnatiTheme
import com.mahilashakti.unnati.util.validateGroupName
import com.mahilashakti.unnati.util.validateInterestRate
import com.mahilashakti.unnati.util.validateLoanAmount
import com.mahilashakti.unnati.util.validateMemberName
import com.mahilashakti.unnati.util.validatePhone
import com.mahilashakti.unnati.util.validateSavingsAmount
import com.mahilashakti.unnati.util.validateTenure
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnnatiTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    UnnatiApp()
                }
            }
        }
    }
}

private enum class Screen { Splash, Onboarding, Login, Dashboard, Members, AddMember, MemberDetail, Savings, Loans, CreateLoan, LoanDetail, Export, Tips, Settings, Help }

@Composable
private fun UnnatiApp(vm: UnnatiViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(Screen.Splash) }
    var selectedLoanId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedMemberId by rememberSaveable { mutableStateOf<Long?>(null) }

    when (screen) {
        Screen.Splash -> SplashScreen {
            if (vm.hasCompletedSetup) {
                screen = if (vm.pin == null) Screen.Dashboard else Screen.Login
            } else {
                screen = Screen.Onboarding
            }
        }
        Screen.Onboarding -> OnboardingScreen { config, pin ->
            vm.completeSetup(config, pin)
            screen = Screen.Dashboard
        }
        Screen.Login -> LoginScreen(vm::verifyPin) { screen = Screen.Dashboard }
        Screen.Dashboard -> AppScaffold(screen, { screen = it }) {
            DashboardScreen(vm, onOpen = { screen = it })
        }
        Screen.Members -> AppScaffold(screen, { screen = it }, floatingAction = {
            FloatingActionButton(onClick = { screen = Screen.AddMember }, containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.PersonAdd, null)
            }
        }) { 
            MembersScreen(vm) { memberId ->
                selectedMemberId = memberId
                screen = Screen.MemberDetail
            } 
        }
        Screen.AddMember -> BackScaffold("Add Member", { screen = Screen.Members }) {
            AddMemberScreen(vm) { screen = Screen.Members }
        }
        Screen.MemberDetail -> BackScaffold("Member Detail", { screen = Screen.Members }) {
            val member = vm.members.find { it.id == selectedMemberId }
            if (member == null) Text("Member not found") else MemberDetailScreen(vm, member)
        }
        Screen.Savings -> AppScaffold(screen, { screen = it }) { SavingsScreen(vm) }
        Screen.Loans -> AppScaffold(screen, { screen = it }, floatingAction = {
            FloatingActionButton(onClick = { screen = Screen.CreateLoan }) { Icon(Icons.Default.Add, null) }
        }) {
            LoansScreen(vm, { screen = Screen.CreateLoan }) {
                selectedLoanId = it
                screen = Screen.LoanDetail
            }
        }
        Screen.CreateLoan -> BackScaffold("Create Loan", { screen = Screen.Loans }) {
            CreateLoanScreen(vm) {
                screen = Screen.Loans
            }
        }
        Screen.LoanDetail -> BackScaffold("Loan Detail", { screen = Screen.Loans }) {
            val loan = vm.loans.firstOrNull { it.id == selectedLoanId }
            if (loan == null) Text("Loan not found") else LoanDetailScreen(vm, loan)
        }
        Screen.Export -> AppScaffold(screen, { screen = it }) { ExportScreen(vm) }
        Screen.Tips -> BackScaffold("Financial Tips", { screen = Screen.Dashboard }) { TipsScreen() }
        Screen.Settings -> BackScaffold("Settings", { screen = Screen.Dashboard }) { SettingsScreen(vm) }
        Screen.Help -> BackScaffold("Help & Support", { screen = Screen.Dashboard }) { HelpScreen() }
    }
}

@Composable
private fun SplashScreen(onDone: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF6A1B9A), Color(0xFFEC407A)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(Modifier.size(112.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Group, null, tint = Color.White, modifier = Modifier.size(62.dp))
            }
            Text("Mahila-Shakti Unnati", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Empowering women-led savings groups", color = Color.White.copy(alpha = 0.88f), textAlign = TextAlign.Center)
            Button(onClick = onDone) { Text("Start") }
        }
    }
}

@Composable
private fun OnboardingScreen(onComplete: (GroupConfig, String?) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var day by rememberSaveable { mutableStateOf("Monday") }
    var rate by rememberSaveable { mutableStateOf("2.0") }
    var pin by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Set up your SHG", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Create the group profile and optional 4-digit PIN for daily access.")
        }
        item { OutlinedTextField(name, { name = it }, label = { Text("Group name") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item { SectionTitle("Weekly meeting day") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                days.take(4).forEach { AssistChip(onClick = { day = it }, label = { Text(it.take(3)) }) }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                days.drop(4).forEach { AssistChip(onClick = { day = it }, label = { Text(it.take(3)) }) }
            }
            Text("Selected: $day", style = MaterialTheme.typography.bodySmall)
        }
        item {
            OutlinedTextField(rate, { rate = it }, label = { Text("Default interest rate (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(pin, { if (it.length <= 4 && it.all(Char::isDigit)) pin = it }, label = { Text("Optional 4-digit PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
        }
        item {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    val parsedRate = rate.toDoubleOrNull()
                    error = validateGroupName(name)
                        ?: parsedRate?.let { validateInterestRate(it) }
                        ?: if (parsedRate == null) "Enter a valid interest rate" else null
                    if (error == null) onComplete(GroupConfig(groupName = name.trim(), meetingDay = day, defaultInterestRate = parsedRate!!), pin.takeIf { it.length == 4 })
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Continue") }
        }
    }
}

@Composable
private fun LoginScreen(verify: (String) -> Boolean, onSuccess: () -> Unit) {
    var pin by rememberSaveable { mutableStateOf("") }
    var attempts by rememberSaveable { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Lock, null, modifier = Modifier.size(58.dp), tint = MaterialTheme.colorScheme.primary)
        Text("Enter Your PIN", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(pin, { if (it.length <= 4 && it.all(Char::isDigit)) pin = it }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), label = { Text("4-digit PIN") })
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            if (verify(pin)) onSuccess() else {
                attempts += 1
                error = "Incorrect PIN. ${5 - attempts} attempts left"
            }
        }, enabled = attempts < 5) { Text(if (attempts < 5) "Unlock" else "Locked") }
    }
}

@Composable
private fun DashboardScreen(vm: UnnatiViewModel, onOpen: (Screen) -> Unit) {
    val stats = vm.stats()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column {
                Text(vm.groupConfig.groupName.ifBlank { "Mahila-Shakti Unnati" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Meeting day: ${vm.groupConfig.meetingDay}", style = MaterialTheme.typography.bodySmall)
            }
        }
        
        item {
            HeroCard(label = "Total Group Savings", value = money(stats.totalSavings))
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("Record Weekly Savings", Icons.Default.Savings, { onOpen(Screen.Savings) }, Modifier.weight(1f), primary = true)
                QuickAction("New Loan Application", Icons.Default.Add, { onOpen(Screen.CreateLoan) }, Modifier.weight(1f), primary = false)
            }
        }

        item {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoCard(modifier = Modifier.weight(1f), label = "Active Loans", value = money(stats.activeLoans), icon = Icons.Default.Payments, progress = 0.65f)
                BentoCard(modifier = Modifier.weight(1f), label = "Group Capital", value = money(stats.totalSavings), icon = Icons.Default.AccountBalance)
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Recent Activity")
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { }) { Text("View All") }
            }
        }

        if (vm.savings.isEmpty() && vm.loans.isEmpty()) {
            item {
                AppCard {
                    Text("No recent activity. Start by recording savings or issuing a loan.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
        } else {
            items(vm.savings.takeLast(2).reversed()) { entry ->
                ActivityItem(vm.memberName(entry.memberId) + " - Savings", entry.weekEnding.toString(), money(entry.amount), true)
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Meeting Reminder", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Text("Your next group meeting is scheduled for this ${vm.groupConfig.meetingDay}.", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Event, contentDescription = "Add to Calendar", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(label: String, value: String) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp
    ) {
        Box(Modifier.fillMaxWidth().padding(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                Text(value, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Surface(color = Color.White.copy(alpha = 0.15f), shape = CircleShape) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Text("+12% from last month", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
            // Decorative circle
            Box(Modifier.size(120.dp).align(Alignment.TopEnd).offset(x = 40.dp, y = (-40).dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)))
        }
    }
}

@Composable
private fun BentoCard(modifier: Modifier = Modifier, label: String, value: String, icon: ImageVector, progress: Float? = null) {
    AppCard(modifier = modifier.fillMaxHeight()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Icon(icon, null, modifier = Modifier.padding(8.dp).size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        progress?.let {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { it },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityItem(title: String, subtitle: String, amount: String, isPositive: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = if (isPositive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                Icon(if (isPositive) Icons.Default.Savings else Icons.Default.Payments, null, modifier = Modifier.padding(8.dp).size(20.dp), tint = if (isPositive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(amount, fontWeight = FontWeight.Bold, color = if (isPositive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
                Surface(color = if (isPositive) Color(0xFF167249) else MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp)) {
                    Text(if (isPositive) "PAID" else "DISBURSED", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MembersScreen(vm: UnnatiViewModel, onMemberClick: (Long) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredMembers = if (searchQuery.isBlank()) vm.members else vm.members.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.phoneNumber.contains(searchQuery)
    }
    val stats = vm.stats()

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search members by name or phone...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                )
            )
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Total Members", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(vm.members.size.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("+2 this month", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 4.dp))
                        }
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Group Savings", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(money(stats.totalSavings), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Last Meeting", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Event, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text("Nov 05, 2024", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Members Directory")
                Text("Showing ${filteredMembers.count()} members", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }

        items(filteredMembers) { member ->
            val memberSavings = vm.savings.filter { it.memberId == member.id && it.status == SavingsStatus.Paid }.sumOf { it.amount }
            val isPaid = vm.savings.any { it.memberId == member.id && it.weekEnding >= LocalDate.now().minusDays(7) && it.status == SavingsStatus.Paid }
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                onClick = { onMemberClick(member.id) }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, if (isPaid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.padding(12.dp), tint = MaterialTheme.colorScheme.outline)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(member.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Total Savings:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(money(memberSavings), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = if (isPaid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                if (isPaid) "Paid" else "Pending",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isPaid) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberDetailScreen(vm: UnnatiViewModel, member: Member) {
    val memberSavings = vm.savings.filter { it.memberId == member.id && it.status == SavingsStatus.Paid }
    val memberLoans = vm.loans.filter { it.memberId == member.id }
    
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.padding(20.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                Text(member.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(member.phoneNumber, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Joined: ${member.joinDate}", style = MaterialTheme.typography.labelSmall)
            }
        }

        item {
            AppCard {
                Text("Financial Summary", fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Saved")
                    Text(money(memberSavings.sumOf { it.amount }), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Active Loans")
                    Text(money(memberLoans.sumOf { it.outstanding }), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        item { SectionTitle("Savings History") }
        if (memberSavings.isEmpty()) {
            item { Text("No savings recorded yet.", style = MaterialTheme.typography.bodySmall) }
        } else {
            items(memberSavings.reversed()) { entry ->
                ActivityItem("Weekly Savings", entry.weekEnding.toString(), money(entry.amount), true)
            }
        }

        item { SectionTitle("Loans History") }
        if (memberLoans.isEmpty()) {
            item { Text("No loans issued yet.", style = MaterialTheme.typography.bodySmall) }
        } else {
            items(memberLoans.reversed()) { loan ->
                AppCard {
                    Text("Loan of ${money(loan.amount)}", fontWeight = FontWeight.Bold)
                    Text("Outstanding: ${money(loan.outstanding)}")
                    Text("Status: ${loan.status}")
                }
            }
        }
    }
}

@Composable
private fun AddMemberScreen(vm: UnnatiViewModel, onSaved: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text("Member name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { if (it.length <= 10 && it.all(Char::isDigit)) phone = it }, label = { Text("Phone number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = {
            error = validateMemberName(name) ?: validatePhone(phone)
            if (error == null) {
                vm.addMember(name, phone).fold({ onSaved() }, { error = it.message })
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save Member") }
    }
}

@Composable
private fun SavingsScreen(vm: UnnatiViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val weekNumber = remember { today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear()) }
    
    // Local state to track toggles before saving
    val ledgerStatuses = remember { mutableStateMapOf<Long, SavingsStatus>() }

    // Sync from vm.savings initially and when it changes
    androidx.compose.runtime.LaunchedEffect(vm.savings.size, vm.members.size) {
        vm.members.forEach { m ->
            val existing = vm.savings.find { it.memberId == m.id && it.weekEnding == today }
            if (!ledgerStatuses.containsKey(m.id)) {
                ledgerStatuses[m.id] = existing?.status ?: SavingsStatus.Pending
            }
        }
    }

    val filteredMembers = if (searchQuery.isBlank()) vm.members else vm.members.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.id.toString().contains(searchQuery)
    }

    val totalCollected = ledgerStatuses.values.count { it == SavingsStatus.Paid } * 500.0

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // Header Section
            Surface(
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("Savings Entry", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(today.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            "Week $weekNumber",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Search members...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            // Ledger List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredMembers) { member ->
                    LedgerRow(
                        member = member,
                        isPaid = ledgerStatuses[member.id] == SavingsStatus.Paid,
                        onToggle = { checked ->
                            ledgerStatuses[member.id] = if (checked) SavingsStatus.Paid else SavingsStatus.Pending
                        }
                    )
                }
            }
        }

        // Summary Floating Panel
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Collected", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(totalCollected), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                Button(
                    onClick = {
                        scope.launch {
                            ledgerStatuses.forEach { (id, status) ->
                                vm.recordSavings(id, 500.0, status, today)
                            }
                            android.widget.Toast.makeText(context, "Ledger saved successfully", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp)
                ) {
                    Text("Save Ledger", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LedgerRow(
    member: Member,
    isPaid: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar Placeholder
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (isPaid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val initials = member.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()
                    Text(
                        initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isPaid) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Column(Modifier.weight(1f)) {
                Text(member.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("SHG ID: ${String.format(Locale.getDefault(), "%04d", member.id)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = if (isPaid) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = CircleShape
                ) {
                    Text(
                        if (isPaid) "Paid" else "Pending",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPaid) Color.White else MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = isPaid,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MaterialTheme.colorScheme.secondary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun LoansScreen(vm: UnnatiViewModel, onCreateLoan: () -> Unit, onLoanClick: (Long) -> Unit) {
    if (vm.loans.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Default.AccountBalance, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                Text("No loans active yet.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.outline)
                Button(onClick = onCreateLoan) {
                    Text("Issue First Loan")
                }
            }
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.loans) { loan ->
                AppCard(onClick = { onLoanClick(loan.id) }) {
                    Text(vm.memberName(loan.memberId), fontWeight = FontWeight.Bold)
                    Text("${money(loan.amount)} at ${loan.interestRate}% for ${loan.tenureMonths} months")
                    Text("Outstanding: ${money(loan.outstanding)} | ${loan.status}")
                }
            }
        }
    }
}

@Composable
private fun CreateLoanScreen(vm: UnnatiViewModel, onCreated: () -> Unit) {
    var selectedMember by rememberSaveable { mutableLongStateOf(vm.members.firstOrNull()?.id ?: 0L) }
    var amount by rememberSaveable { mutableStateOf("10000") }
    var rate by rememberSaveable { mutableStateOf(vm.groupConfig.defaultInterestRate.toString()) }
    var tenure by rememberSaveable { mutableStateOf("6") }
    var error by remember { mutableStateOf<String?>(null) }
    val capital = vm.stats().totalSavings - vm.stats().activeLoans

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Available group funds: ${money(capital)}", fontWeight = FontWeight.Bold) }
        items(vm.members) { member -> AssistChip(onClick = { selectedMember = member.id }, label = { Text(if (selectedMember == member.id) "${member.name} selected" else member.name) }) }
        item { OutlinedTextField(amount, { amount = it }, label = { Text("Loan amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(rate, { rate = it }, label = { Text("Interest rate (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(tenure, { tenure = it }, label = { Text("Tenure months") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
        item {
            val loan = Loan(0, selectedMember, amount.toDoubleOrNull() ?: 0.0, rate.toDoubleOrNull() ?: 0.0, tenure.toIntOrNull() ?: 0)
            AppCard {
                Text("Total repayable: ${money(loan.totalRepayable)}")
                Text("Estimated EMI: ${money(if (loan.tenureMonths > 0) loan.totalRepayable / loan.tenureMonths else 0.0)}")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                val loanAmount = amount.toDoubleOrNull() ?: 0.0
                val parsedRate = rate.toDoubleOrNull() ?: 0.0
                val parsedTenure = tenure.toIntOrNull() ?: 0
                error = validateLoanAmount(loanAmount, capital)
                    ?: validateInterestRate(parsedRate)
                    ?: validateTenure(parsedTenure)
                if (error == null) {
                    vm.createLoan(selectedMember, loanAmount, parsedRate, parsedTenure)
                        .fold({ onCreated() }, { error = it.message })
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Issue Loan") }
        }
    }
}

@Composable
private fun LoanDetailScreen(vm: UnnatiViewModel, loan: Loan) {
    var amount by rememberSaveable { mutableStateOf("1000") }
    var message by remember { mutableStateOf<String?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            AppCard {
                Text(vm.memberName(loan.memberId), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text("Principal: ${money(loan.amount)}")
                Text("Total repayable: ${money(loan.totalRepayable)}")
                Text("Paid: ${money(loan.amountPaid)}")
                Text("Outstanding: ${money(loan.outstanding)}")
            }
        }
        item {
            SectionTitle("Record repayment")
            OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Button(onClick = {
                val value = amount.toDoubleOrNull() ?: 0.0
                if (value <= 0.0) message = "Enter a valid amount" else {
                    vm.recordRepayment(loan.id, value).fold({ message = "Repayment recorded" }, { message = it.message })
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Confirm Payment") }
        }
    }
}

@Composable
private fun ExportScreen(vm: UnnatiViewModel) {
    val context = LocalContext.current
    val report = buildString {
        appendLine("Mahila-Shakti Unnati Report")
        appendLine("Members: ${vm.members.size}")
        appendLine("Savings: ${money(vm.stats().totalSavings)}")
        appendLine("Active loans: ${money(vm.stats().activeLoans)}")
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { AppCard { Text(report) } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { shareReport(context, report) }) { Icon(Icons.Default.Share, null); Spacer(Modifier.width(6.dp)); Text("Share") }
                OutlinedButton(onClick = { copyReport(context, report) }) { Icon(Icons.Default.ContentCopy, null); Spacer(Modifier.width(6.dp)); Text("Copy") }
            }
        }
    }
}

@Composable
private fun TipsScreen() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(listOf(
            "Record savings on the same weekday every week.",
            "Review loan eligibility before issuing a fresh loan.",
            "Keep emergency funds separate from loan capital.",
            "Export a report after every monthly meeting.",
        )) { tip -> AppCard { Text(tip) } }
    }
}

@Composable
private fun SettingsScreen(vm: UnnatiViewModel) {
    var name by remember { mutableStateOf(vm.groupConfig.groupName) }
    var day by remember { mutableStateOf(vm.groupConfig.meetingDay) }
    var rate by remember { mutableStateOf(vm.groupConfig.defaultInterestRate.toString()) }
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            AppCard {
                Text("Group Configuration", fontWeight = FontWeight.Bold)
                OutlinedTextField(name, { name = it }, label = { Text("Group Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(rate, { rate = it }, label = { Text("Default Interest Rate (%)") }, modifier = Modifier.fillMaxWidth())
                
                Text("Meeting Day", style = MaterialTheme.typography.labelMedium)
                val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    days.take(4).forEach { d ->
                        AssistChip(onClick = { day = d }, label = { Text(d.take(3)) }, border = if (day == d) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    days.drop(4).forEach { d ->
                        AssistChip(onClick = { day = d }, label = { Text(d.take(3)) }, border = if (day == d) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null)
                    }
                }
                
                Button(
                    onClick = { vm.updateGroupConfig(name, day, rate.toDoubleOrNull() ?: 2.0) },
                    modifier = Modifier.align(Alignment.End)
                ) { Text("Update Group Settings") }
            }
        }
        item { AppCard { Text("PIN protection: ${if (vm.pin == null) "Off" else "On"}") } }
        item {
            Button(onClick = { /* Add backup logic */ }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Lock, null)
                Spacer(Modifier.width(8.dp))
                Text("Backup to Firebase")
            }
        }
    }
}

@Composable
private fun HelpScreen() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(listOf("How to add members", "How to record savings", "How to create a loan", "How to export data")) { item ->
            AppCard { Text(item, fontWeight = FontWeight.Bold); Text("Open this topic during facilitator training.") }
        }
        item { AppCard { Text("Support", fontWeight = FontWeight.Bold); Text("support@mahilashakti.com"); Text("1800-000-0000") } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(
    current: Screen,
    navigate: (Screen) -> Unit,
    floatingAction: @Composable (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mahila-Shakti Unnati", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navigate(Screen.Settings) }) {
                        Surface(Modifier.size(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Icon(Icons.Default.Settings, null, modifier = Modifier.padding(6.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        bottomBar = {
            NavigationBar {
                NavItem(current, Screen.Dashboard, Icons.Default.Home, "Home", navigate)
                NavItem(current, Screen.Members, Icons.Default.Group, "Members", navigate)
                NavItem(current, Screen.Savings, Icons.Default.Savings, "Savings", navigate)
                NavItem(current, Screen.Loans, Icons.Default.AccountBalance, "Loans", navigate)
                NavItem(current, Screen.Export, Icons.Default.Share, "Export", navigate)
            }
        },
        floatingActionButton = {
            if (floatingAction != null) {
                floatingAction()
            }
        },
        content = { padding -> Box(Modifier.padding(padding)) { content(padding) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackScaffold(title: String, onBack: () -> Unit, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            )
        },
        content = { padding -> Box(Modifier.padding(padding)) { content(padding) } },
    )
}

@Composable
private fun RowScope.NavItem(current: Screen, target: Screen, icon: ImageVector, label: String, navigate: (Screen) -> Unit) {
    NavigationBarItem(
        selected = current == target,
        onClick = { navigate(target) },
        icon = { Icon(icon, label) },
        label = { Text(label) },
    )
}

@Composable
private fun AppCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    if (onClick == null) {
        Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = shape, elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        }
    } else {
        Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = shape, elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = true) {
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.height(IntrinsicSize.Max),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = Color.White.copy(alpha = 0.2f), shape = CircleShape) {
                    Icon(icon, null, modifier = Modifier.padding(8.dp).size(20.dp), tint = Color.White)
                }
                Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(IntrinsicSize.Max),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(12.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.secondary)
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

private fun money(value: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(value)

private fun shareReport(context: Context, report: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Mahila-Shakti Unnati Report")
        putExtra(Intent.EXTRA_TEXT, report)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share report"))
}

private fun copyReport(context: Context, report: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Unnati report", report))
}
