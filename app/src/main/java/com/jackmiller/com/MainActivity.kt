package com.jackmiller.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

private val JBBlue = Color(0xFF0A74FF)
private val JBOrange = Color(0xFFFF7A00)
private val JBNavy = Color(0xFF0B2F6B)
private val JBGreen = Color(0xFF00A94F)
private val JBRed = Color(0xFFE53935)

data class Account(val code:String,val name:String,val game:String,val login:String,val password:String,val sold:Boolean)
data class MoneyEntry(val id:Long,val title:String,val amount:Long,val income:Boolean,val createdAt:Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("jbjack", MODE_PRIVATE)
        setContent {
            var accounts by remember { mutableStateOf(readAccounts(prefs.getString("accounts","[]") ?: "[]")) }
            var transactions by remember { mutableStateOf(readTransactions(prefs.getString("transactions","[]") ?: "[]")) }
            var tab by remember { mutableIntStateOf(0) }
            var selectedCode by remember { mutableStateOf<String?>(null) }
            var editingCode by remember { mutableStateOf<String?>(null) }
            var confirmDelete by remember { mutableStateOf(false) }
            var name by remember { mutableStateOf("") }
            var game by remember { mutableStateOf("Roblox") }
            var login by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var showPassword by remember { mutableStateOf(false) }
            var balance by remember { mutableLongStateOf(prefs.getLong("balance",0L)) }
            var amount by remember { mutableStateOf("") }
            var note by remember { mutableStateOf("") }
            fun persist() {
                val arr=JSONArray()
                accounts.forEach { a -> arr.put(JSONObject().put("code",a.code).put("name",a.name).put("game",a.game).put("login",a.login).put("password",a.password).put("sold",a.sold)) }
                val txArr=JSONArray()
                transactions.forEach { t -> txArr.put(JSONObject().put("id",t.id).put("title",t.title).put("amount",t.amount).put("income",t.income).put("createdAt",t.createdAt)) }
                prefs.edit().putString("accounts",arr.toString()).putString("transactions",txArr.toString()).putLong("balance",balance).apply()
            }
            MaterialTheme(colorScheme=lightColorScheme(primary=JBBlue,secondary=JBOrange,background=Color(0xFFF3F7FF))) {
                Scaffold(containerColor=Color(0xFFF3F7FF), bottomBar={
                    NavigationBar(containerColor=Color.White) {
                        listOf("HOME","SALDO","TAMBAH","PENGATURAN").forEachIndexed { i,label ->
                            NavigationBarItem(selected=tab==i,onClick={tab=i},icon={
                                Icon(when(i){0->Icons.Default.Home;1->Icons.Default.AccountBalanceWallet;2->Icons.Default.AddCircle;else->Icons.Default.Settings},contentDescription=null,tint=if(i==2) JBOrange else JBBlue)
                            },label={Text(label,fontSize=9.sp)})
                        }
                    }
                }) { pad ->
                    Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
                        when(tab) {
                            0 -> {
                                Text("JBJ",fontSize=28.sp,fontWeight=FontWeight.Black,color=JBNavy)
                                Text("Jual Beli Akun Game Aman, Cepat, Terpercaya",fontSize=12.sp,color=Color.Gray)
                                Spacer(Modifier.height(14.dp))
                                Card(colors=CardDefaults.cardColors(containerColor=JBBlue),shape=RoundedCornerShape(24.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                        Text("SALDO TERCATAT",color=Color.White)
                                        Text(rupiah(balance),fontSize=28.sp,fontWeight=FontWeight.Bold,color=Color.White)
                                        Text("${accounts.count{!it.sold}} akun READY • ${accounts.count{it.sold}} SOLD",color=Color.White)
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Text("Daftar Akun",fontSize=20.sp,fontWeight=FontWeight.Bold,color=JBNavy)
                                accounts.firstOrNull { it.code == selectedCode }?.let { a -> AlertDialog(onDismissRequest={selectedCode=null},title={Text(a.name)},text={Text("Kode: " + a.code + "\nGame: " + a.game + "\nLogin: " + a.login + "\nPassword: ••••••••\nStatus: " + if(a.sold) "SOLD" else "READY")},confirmButton={TextButton(onClick={name=a.name;game=a.game;login=a.login;password=a.password;editingCode=a.code;selectedCode=null;tab=2}){Text("EDIT")}},dismissButton={Row { TextButton(onClick={accounts=accounts.map{if(it.code==a.code)it.copy(sold=!it.sold)else it};persist();selectedCode=null}){Text(if(a.sold) "UBAH KE READY" else "UBAH KE SOLD")}; TextButton(onClick={confirmDelete=true}){Text("HAPUS",color=JBRed)} }}) }
                                if(confirmDelete) AlertDialog(onDismissRequest={confirmDelete=false},title={Text("Hapus akun?")},text={Text("Data akun akan dihapus dari perangkat.")},confirmButton={TextButton(onClick={accounts=accounts.filterNot{it.code==selectedCode};persist();confirmDelete=false;selectedCode=null}){Text("HAPUS",color=JBRed)}},dismissButton={TextButton(onClick={confirmDelete=false}){Text("BATAL")}})
                                LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                                    items(accounts,key={it.code}) { a ->
                                        Card(onClick={selectedCode=a.code},border=BorderStroke(2.dp,Color.Black),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                                            Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(a.name,fontWeight=FontWeight.Bold)
                                                    Text("${a.code} • ${a.game}",fontSize=12.sp,color=Color.Gray)
                                                    Text(if(a.sold)"SOLD" else "READY",fontWeight=FontWeight.Bold,color=if(a.sold)JBRed else JBGreen)
                                                }
                                                Checkbox(checked=a.sold,onCheckedChange={v->accounts=accounts.map{if(it.code==a.code)it.copy(sold=v)else it};persist()})
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                Text("Saldo",fontSize=26.sp,fontWeight=FontWeight.Bold,color=JBNavy)
                                Text(rupiah(balance),fontSize=30.sp,fontWeight=FontWeight.Black)
                                OutlinedTextField(amount,{amount=it.filter(Char::isDigit)},label={Text("Jumlah transaksi (Rp)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
                                OutlinedTextField(note,{note=it},label={Text("Keterangan")},modifier=Modifier.fillMaxWidth())
                                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Button(onClick={val n=amount.toLongOrNull();if(n!=null&&n>0){balance+=n;transactions=transactions+MoneyEntry(System.currentTimeMillis(),note.ifBlank{"Uang Masuk"},n,true,System.currentTimeMillis());persist();amount="";note=""}},modifier=Modifier.weight(1f)){Text("Uang Masuk")}
                                    Button(onClick={val n=amount.toLongOrNull();if(n!=null&&n>0&&n<=balance){balance-=n;transactions=transactions+MoneyEntry(System.currentTimeMillis(),note.ifBlank{"Uang Keluar"},n,false,System.currentTimeMillis());persist();amount="";note=""}},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=JBRed)){Text("Uang Keluar")}
                                }
                                Spacer(Modifier.height(16.dp))
                                Text("Riwayat Transaksi",fontSize=18.sp,fontWeight=FontWeight.Bold,color=JBNavy)
                                if(transactions.isEmpty()) Text("Belum ada transaksi.",color=Color.Gray)
                                LazyColumn(modifier=Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                    items(transactions.sortedByDescending { it.createdAt },key={it.id}) { tx ->
                                        Card(border=BorderStroke(1.dp,Color.Black),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                                            Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(tx.title.ifBlank { if(tx.income) "Uang Masuk" else "Uang Keluar" },fontWeight=FontWeight.SemiBold)
                                                    Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(tx.createdAt)),fontSize=11.sp,color=Color.Gray)
                                                }
                                                Text((if(tx.income) "+" else "-")+rupiah(tx.amount),fontWeight=FontWeight.Bold,color=if(tx.income)JBGreen else JBRed)
                                            }
                                        }
                                    }
                                }
                            }
                            2 -> {
                                Text(if(editingCode==null) "Tambah Data Akun" else "Edit Data Akun",fontSize=24.sp,fontWeight=FontWeight.Bold,color=JBNavy)
                                val next=(accounts.mapNotNull{it.code.removePrefix("JCK").toIntOrNull()}.maxOrNull()?:0)+1
                                Text(if(editingCode==null) "Kode otomatis JCK" + next.toString().padStart(3, '0') else "Kode akun: " + editingCode,color=JBBlue)
                                OutlinedTextField(name,{name=it},label={Text("Nama akun")},modifier=Modifier.fillMaxWidth())
                                var expanded by remember { mutableStateOf(false) }
                                Box {
                                    OutlinedButton(onClick={expanded=true}){Text("Game: $game")}
                                    DropdownMenu(expanded,{expanded=false}){listOf("Roblox","Free Fire","Mobile Legends","PUBG Mobile","Genshin Impact","Valorant","Minecraft","Lainnya").forEach{DropdownMenuItem(text={Text(it)},onClick={game=it;expanded=false})}}
                                }
                                OutlinedTextField(login,{login=it},label={Text("Email / Username / ID")},modifier=Modifier.fillMaxWidth())
                                OutlinedTextField(password,{password=it},label={Text("Password")},visualTransformation=if(showPassword) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),trailingIcon={IconButton(onClick={showPassword=!showPassword}){Icon(if(showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,contentDescription=if(showPassword) "Sembunyikan password" else "Lihat password")}},modifier=Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                Button(onClick={
                                    if(name.isNotBlank()&&login.isNotBlank()){
                                        val updated=Account(editingCode ?: "JCK${next.toString().padStart(3,'0')}",name,game,login,password,accounts.firstOrNull{it.code==editingCode}?.sold ?: false)
                                        accounts=if(editingCode==null) accounts+updated else accounts.map{if(it.code==editingCode)updated else it}
                                        persist();name="";login="";password="";showPassword=false;editingCode=null;tab=0
                                    }
                                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=JBOrange),shape=RoundedCornerShape(18.dp)){Text(if(editingCode==null) "SIMPAN AKUN" else "SIMPAN PERUBAHAN",color=Color.Black,fontWeight=FontWeight.Bold)}
                            }
                            else -> {
                                Text("Pengaturan",fontSize=26.sp,fontWeight=FontWeight.Bold,color=JBNavy)
                                Text("JB Jack (JBJ) • Versi 1.0.0")
                                Text("Create By: Avai d Erlangga")
                                Text("Data disimpan secara lokal di perangkat.")
                                Text("Package: com.jackmiller.com")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun readAccounts(raw:String):List<Account> = try {
    val arr=JSONArray(raw)
    (0 until arr.length()).map { i -> arr.getJSONObject(i).let { Account(it.optString("code"),it.optString("name"),it.optString("game"),it.optString("login"),it.optString("password"),it.optBoolean("sold")) } }
} catch(_:Exception){ emptyList() }

private fun rupiah(value:Long):String = NumberFormat.getCurrencyInstance(Locale("id","ID")).format(value).replace(",00","")

private fun readTransactions(raw:String):List<MoneyEntry> = try {
    val arr=JSONArray(raw)
    (0 until arr.length()).map { i -> arr.getJSONObject(i).let { MoneyEntry(it.optLong("id"),it.optString("title"),it.optLong("amount"),it.optBoolean("income"),it.optLong("createdAt")) } }
} catch(_:Exception){ emptyList() }
