package com.jackmiller.com

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val JBBlue = Color(0xFF0A74FF)
private val JBOrange = Color(0xFFFF7A00)
private val JBNavy = Color(0xFF0B2F6B)
private val JBGreen = Color(0xFF00A94F)
private val JBRed = Color(0xFFE53935)

data class Account(val code:String,val name:String,val game:String,val login:String,val password:String,val sold:Boolean)
data class MoneyEntry(val id:Long,val title:String,val amount:Long,val income:Boolean,val createdAt:Long)
data class StockItem(val id:Long,val code:String,val name:String,val stock:Int,val unit:String)
data class StockMove(val id:Long,val code:String,val name:String,val type:String,val quantity:Int,val note:String,val createdAt:Long)

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs=getSharedPreferences("jbjack",MODE_PRIVATE)
        setContent {
            var accounts by remember { mutableStateOf(readAccounts(prefs.getString("accounts","[]") ?: "[]")) }
            var transactions by remember { mutableStateOf(readTransactions(prefs.getString("transactions","[]") ?: "[]")) }
            var stockItems by remember { mutableStateOf(readStockItems(prefs.getString("stock_items","[]") ?: "[]")) }
            var stockMoves by remember { mutableStateOf(readStockMoves(prefs.getString("stock_moves","[]") ?: "[]")) }
            var balance by remember { mutableLongStateOf(prefs.getLong("balance",0L)) }
            var tab by remember { mutableIntStateOf(0) }
            var selectedAccount by remember { mutableStateOf<String?>(null) }
            var selectedStock by remember { mutableStateOf<Long?>(null) }
            var deleteAccount by remember { mutableStateOf(false) }
            var deleteStock by remember { mutableStateOf(false) }
            var clearHistory by remember { mutableStateOf(false) }
            var editCode by remember { mutableStateOf<String?>(null) }
            var editStockId by remember { mutableStateOf<Long?>(null) }
            var formType by remember { mutableStateOf("account") }
            var addAccountLabel by remember { mutableStateOf(prefs.getString("add_account_label", "Tambah Akun") ?: "Tambah Akun") }
            var addItemLabel by remember { mutableStateOf(prefs.getString("add_item_label", "Tambah Barang") ?: "Tambah Barang") }
            var editingAddLabel by remember { mutableStateOf<String?>(null) }
            var labelDraft by remember { mutableStateOf("") }
            var accountName by remember { mutableStateOf("") }
            var game by remember { mutableStateOf("Roblox") }
            var login by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var showPassword by remember { mutableStateOf(false) }
            var itemName by remember { mutableStateOf("") }
            var itemUnit by remember { mutableStateOf("unit") }
            var itemStock by remember { mutableStateOf("") }
            var moneyAmount by remember { mutableStateOf("") }
            var moneyNote by remember { mutableStateOf("") }
            var search by remember { mutableStateOf("") }
            var filter by remember { mutableStateOf("Semua") }
            var dark by remember { mutableStateOf(prefs.getBoolean("dark",false)) }
            var english by remember { mutableStateOf(prefs.getBoolean("english",false)) }
            var palette by remember { mutableIntStateOf(prefs.getInt("palette",0).coerceIn(0,4)) }
            var font by remember { mutableStateOf(prefs.getString("font","Sans") ?: "Sans") }
            var uiStyle by remember { mutableStateOf(prefs.getString("ui_style","Original") ?: "Original") }
            var error by remember { mutableStateOf("") }
            val colors=listOf(
                Pair(Color(0xFF0A74FF),Color(0xFF0B2F6B)),
                Pair(Color(0xFFF47721),Color(0xFF8A3E16)),
                Pair(Color(0xFF159B76),Color(0xFF075D48)),
                Pair(Color(0xFF8956C7),Color(0xFF513184)),
                Pair(Color(0xFFDB5A78),Color(0xFF91334C))
            )
            val primary=colors[palette].first
            val secondary=colors[palette].second
            val bg=if(dark) Color(0xFF171B23) else Color(0xFFF3F7FF)
            val surface=if(dark) Color(0xFF252B36) else Color.White
            val ink=if(dark) Color(0xFFF2F5FA) else Color(0xFF17243A)
            val muted=if(dark) Color(0xFFB7C1D0) else Color(0xFF68758A)
            val family=when(font){"Serif"->FontFamily.Serif;"Mono"->FontFamily.Monospace;else->FontFamily.SansSerif}
            val radius=when(uiStyle){"Simpel"->9;"Elegant"->15;"PixelUI"->4;"Cute"->28;else->20}
            fun persist() {
                val aa=JSONArray()
                accounts.forEach { aa.put(JSONObject().put("code",it.code).put("name",it.name).put("game",it.game).put("login",it.login).put("password",it.password).put("sold",it.sold)) }
                val tt=JSONArray()
                transactions.forEach { tt.put(JSONObject().put("id",it.id).put("title",it.title).put("amount",it.amount).put("income",it.income).put("createdAt",it.createdAt)) }
                val ii=JSONArray()
                stockItems.forEach { ii.put(JSONObject().put("id",it.id).put("code",it.code).put("name",it.name).put("stock",it.stock).put("unit",it.unit)) }
                val mm=JSONArray()
                stockMoves.forEach { mm.put(JSONObject().put("id",it.id).put("code",it.code).put("name",it.name).put("type",it.type).put("quantity",it.quantity).put("note",it.note).put("createdAt",it.createdAt)) }
                prefs.edit().putString("accounts",aa.toString()).putString("transactions",tt.toString()).putString("stock_items",ii.toString()).putString("stock_moves",mm.toString()).putLong("balance",balance).apply()
            }
            fun toast(s:String){Toast.makeText(this,s,Toast.LENGTH_SHORT).show()}
            fun money(n:Long)=NumberFormat.getCurrencyInstance(Locale("id","ID")).format(n).replace(",00","")
            fun date(n:Long)=SimpleDateFormat("dd MMM yyyy, HH:mm",Locale("id","ID")).format(Date(n))
            fun nextAccount():String { val n=(accounts.mapNotNull{it.code.removePrefix("JCK").toIntOrNull()}.maxOrNull() ?: -1)+1;return "JCK"+n.toString().padStart(3,'0') }
            fun nextItem():String { val n=(stockItems.mapNotNull{it.code.removePrefix("JBP").toIntOrNull()}.maxOrNull() ?: -1)+1;return "JBP"+n.toString().padStart(3,'0') }
            MaterialTheme(colorScheme=if(dark) darkColorScheme(primary=primary,secondary=JBOrange,background=bg,surface=surface,onSurface=ink) else lightColorScheme(primary=primary,secondary=JBOrange,background=bg,surface=surface,onSurface=ink)) {
                Scaffold(containerColor=bg,bottomBar={
                    NavigationBar(containerColor=surface) {
                        val labels=if(english) listOf("HOME","MONEY","ADD","RECORDS","SETTINGS") else listOf("BERANDA","SALDO","TAMBAH","CATATAN","SETELAN")
                        val icons=listOf(Icons.Default.Home,Icons.Default.AccountBalanceWallet,Icons.Default.AddCircle,Icons.Default.ReceiptLong,Icons.Default.Settings)
                        labels.forEachIndexed { i,label -> NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(icons[i],contentDescription=label)},label={Text(label,fontSize=8.sp,fontFamily=family)}) }
                    }
                }) { pad ->
                    Column(Modifier.fillMaxSize().padding(pad).padding(horizontal=14.dp,vertical=10.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("JB JACK",fontSize=23.sp,fontWeight=FontWeight.Black,color=primary,fontFamily=family)
                                Text(if(english)"Safe, Fast & Trusted Game Account Trading" else "Jual Beli Akun Game Aman, Cepat, Terpercaya",fontSize=10.sp,color=muted)
                            }
                            Text("JBJ",fontSize=12.sp,fontWeight=FontWeight.Bold,color=secondary)
                        }
                        Spacer(Modifier.height(10.dp))
                        when(tab) {
                            0 -> {
                                LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.fillMaxSize()) {
                                    item {
                                        Card(colors=CardDefaults.cardColors(containerColor=primary),shape=RoundedCornerShape(radius.dp)) {
                                            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                                                Text(if(english)"TOTAL BALANCE" else "TOTAL SALDO",color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
                                                Text(money(balance),fontSize=27.sp,fontWeight=FontWeight.Black,color=Color.White)
                                                Text(accounts.count{!it.sold}.toString()+" READY  •  "+accounts.count{it.sold}+" SOLD  •  "+stockItems.sumOf{it.stock}+" stok",color=Color.White,fontSize=12.sp)
                                            }
                                        }
                                    }
                                    item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        Button(onClick={tab=1},modifier=Modifier.weight(1f)){Text(if(english)"Money in/out" else "Uang Masuk/Keluar",fontSize=11.sp)}
                                        OutlinedButton(onClick={tab=2;formType="account"},modifier=Modifier.weight(1f)){Text(if(english)"Add account" else "Tambah Akun",fontSize=11.sp)}
                                    } }
                                    item { Text(if(english)"Game Accounts" else "Daftar Akun Game",fontSize=18.sp,fontWeight=FontWeight.Bold,color=ink) }
                                    item { OutlinedTextField(search,{search=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text(if(english)"Search name, code, game" else "Cari nama, kode, game")},leadingIcon={Icon(Icons.Default.Search,null)}) }
                                    item { Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                        listOf("Semua","READY","SOLD").forEach { f -> FilterChip(selected=filter==f,onClick={filter=f},label={Text(if(english&&f=="Semua")"All" else f)}) }
                                    } }
                                    val visible=accounts.filter{(filter=="Semua"||(filter=="READY"&&!it.sold)||(filter=="SOLD"&&it.sold))&&(it.name.contains(search,true)||it.code.contains(search,true)||it.game.contains(search,true))}
                                    if(visible.isEmpty()) item { Text(if(english)"No accounts yet." else "Belum ada akun. Tekan Tambah untuk mulai.",color=muted) }
                                    items(visible,key={it.code}) { a ->
                                        Card(onClick={selectedAccount=a.code},border=BorderStroke(1.dp,if(dark)Color(0xFF485365) else Color(0xFF17243A)),colors=CardDefaults.cardColors(containerColor=surface),shape=RoundedCornerShape(radius.dp)) {
                                            Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(a.name,fontWeight=FontWeight.Bold,color=ink,fontFamily=family)
                                                    Text(a.code+" • "+a.game,fontSize=11.sp,color=muted)
                                                    Text(if(a.sold)"SOLD" else "READY",fontWeight=FontWeight.Bold,fontSize=11.sp,color=if(a.sold)JBRed else JBGreen)
                                                }
                                                Checkbox(checked=a.sold,onCheckedChange={v->accounts=accounts.map{if(it.code==a.code)it.copy(sold=v)else it};persist()})
                                            }
                                        }
                                    }
                                    item { Text("Create By : Avai d Erlangga",fontSize=10.sp,color=muted,modifier=Modifier.fillMaxWidth().padding(8.dp)) }
                                }
                            }
                            1 -> {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                    Text(if(english)"Balance & Cashflow" else "Saldo & Keuangan",fontSize=23.sp,fontWeight=FontWeight.Bold,color=ink)
                                    Card(colors=CardDefaults.cardColors(containerColor=primary),shape=RoundedCornerShape(radius.dp)){Column(Modifier.fillMaxWidth().padding(18.dp)){Text(if(english)"CURRENT BALANCE" else "SALDO SAAT INI",color=Color.White);Text(money(balance),fontSize=28.sp,color=Color.White,fontWeight=FontWeight.Black)}}
                                    OutlinedTextField(moneyAmount,{moneyAmount=it.filter(Char::isDigit);error=""},modifier=Modifier.fillMaxWidth(),label={Text(if(english)"Amount (IDR)" else "Jumlah transaksi (Rp)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
                                    OutlinedTextField(moneyNote,{moneyNote=it},modifier=Modifier.fillMaxWidth(),label={Text(if(english)"Description" else "Keterangan")},singleLine=true)
                                    if(error.isNotBlank())Text(error,color=JBRed,fontSize=12.sp)
                                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        Button(onClick={val n=moneyAmount.toLongOrNull();if(n==null||n<=0)error="Masukkan nominal yang benar." else {balance+=n;transactions=transactions+MoneyEntry(System.currentTimeMillis(),moneyNote.ifBlank{"Uang Masuk"},n,true,System.currentTimeMillis());persist();moneyAmount="";moneyNote="";toast("Uang masuk tersimpan")}},modifier=Modifier.weight(1f)){Text(if(english)"Income +" else "Uang Masuk +",fontSize=11.sp)}
                                        Button(onClick={val n=moneyAmount.toLongOrNull();if(n==null||n<=0)error="Masukkan nominal yang benar." else if(n>balance)error="Saldo tidak mencukupi." else {balance-=n;transactions=transactions+MoneyEntry(System.currentTimeMillis(),moneyNote.ifBlank{"Uang Keluar"},n,false,System.currentTimeMillis());persist();moneyAmount="";moneyNote="";toast("Uang keluar tersimpan")}},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=JBRed)){Text(if(english)"Expense -" else "Uang Keluar -",fontSize=11.sp)}
                                    }
                                    Text(if(english)"Transaction history" else "Riwayat Transaksi",fontSize=18.sp,fontWeight=FontWeight.Bold,color=ink)
                                    if(transactions.isEmpty())Text(if(english)"No transactions yet." else "Belum ada riwayat uang.",color=muted)
                                    transactions.sortedByDescending{it.createdAt}.forEach { tx ->
                                        Card(colors=CardDefaults.cardColors(containerColor=surface),border=BorderStroke(1.dp,muted.copy(alpha=.25f))){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(tx.title,fontWeight=FontWeight.SemiBold,color=ink);Text(date(tx.createdAt),fontSize=10.sp,color=muted)};Text((if(tx.income)"+" else "-")+money(tx.amount),fontWeight=FontWeight.Bold,color=if(tx.income)JBGreen else JBRed)}}
                                    }
                                }
                            }
                            2 -> {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                    Text(if(english)"Add & Manage Data" else "Tambah & Kelola Data",fontSize=23.sp,fontWeight=FontWeight.Bold,color=ink)
                                    Row(horizontalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.fillMaxWidth()) {
                                        Card(onClick={formType="item";editStockId=null},modifier=Modifier.weight(1f).height(112.dp),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=surface),border=BorderStroke(1.5.dp,if(formType=="item")primary else muted.copy(alpha=.25f))) {
                                            Row(Modifier.fillMaxSize().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.Center) {
                                                    Icon(Icons.Default.Inventory2,null,tint=primary,modifier=Modifier.size(27.dp))
                                                    Spacer(Modifier.height(8.dp))
                                                    Text(addItemLabel,fontWeight=FontWeight.Bold,fontSize=13.sp,color=ink)
                                                }
                                                IconButton(onClick={labelDraft=addItemLabel;editingAddLabel="item"}) { Icon(Icons.Default.Edit,null,tint=primary) }
                                            }
                                        }
                                        Card(onClick={formType="account";editCode=null},modifier=Modifier.weight(1f).height(112.dp),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=surface),border=BorderStroke(1.5.dp,if(formType=="account")primary else muted.copy(alpha=.25f))) {
                                            Row(Modifier.fillMaxSize().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.Center) {
                                                    Icon(Icons.Default.PersonAdd,null,tint=primary,modifier=Modifier.size(27.dp))
                                                    Spacer(Modifier.height(8.dp))
                                                    Text(addAccountLabel,fontWeight=FontWeight.Bold,fontSize=13.sp,color=ink)
                                                }
                                                IconButton(onClick={labelDraft=addAccountLabel;editingAddLabel="account"}) { Icon(Icons.Default.Edit,null,tint=primary) }
                                            }
                                        }
                                    }
                                    if(formType=="account") {
                                        Text(if(editCode==null)"Kode otomatis: "+nextAccount() else "Kode akun: "+editCode,color=primary,fontWeight=FontWeight.Bold)
                                        OutlinedTextField(accountName,{accountName=it},modifier=Modifier.fillMaxWidth(),label={Text(if(english)"Account name" else "Nama akun")},singleLine=true)
                                        var expanded by remember{mutableStateOf(false)}
                                        ExposedDropdownMenuBox(expanded=expanded,onExpandedChange={expanded=it}) {
                                            OutlinedTextField(game,{},readOnly=true,modifier=Modifier.menuAnchor().fillMaxWidth(),label={Text("Game")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(expanded)})
                                            ExposedDropdownMenu(expanded=expanded,onDismissRequest={expanded=false}){listOf("Roblox","Free Fire","Mobile Legends","PUBG Mobile","Genshin Impact","Valorant","Minecraft","Lainnya").forEach{DropdownMenuItem(text={Text(it)},onClick={game=it;expanded=false})}}
                                        }
                                        OutlinedTextField(login,{login=it},modifier=Modifier.fillMaxWidth(),label={Text("Email / Username / ID")},singleLine=true)
                                        OutlinedTextField(password,{password=it},modifier=Modifier.fillMaxWidth(),label={Text("Password")},visualTransformation=if(showPassword)VisualTransformation.None else PasswordVisualTransformation(),trailingIcon={IconButton(onClick={showPassword=!showPassword}){Icon(if(showPassword)Icons.Default.VisibilityOff else Icons.Default.Visibility,null)}})
                                        Button(onClick={if(accountName.isBlank()||login.isBlank())toast("Nama akun dan login wajib diisi.") else {val code=editCode?:nextAccount();val old=accounts.firstOrNull{it.code==editCode};val a=Account(code,accountName.trim(),game,login.trim(),password,old?.sold?:false);accounts=if(editCode==null)accounts+a else accounts.map{if(it.code==editCode)a else it};persist();accountName="";login="";password="";editCode=null;showPassword=false;tab=0;toast("Akun tersimpan")}},modifier=Modifier.fillMaxWidth()){Text(if(editCode==null)"SIMPAN AKUN" else "SIMPAN PERUBAHAN")}
                                        if(editCode!=null)TextButton(onClick={editCode=null;accountName="";login="";password=""}){Text("Batal edit")}
                                    } else {
                                        Text(if(editStockId==null)"Kode otomatis: "+nextItem() else "Edit barang",color=primary,fontWeight=FontWeight.Bold)
                                        OutlinedTextField(itemName,{itemName=it},modifier=Modifier.fillMaxWidth(),label={Text("Nama barang")},singleLine=true)
                                        OutlinedTextField(itemStock,{itemStock=it.filter(Char::isDigit)},modifier=Modifier.fillMaxWidth(),label={Text("Stok awal")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
                                        OutlinedTextField(itemUnit,{itemUnit=it},modifier=Modifier.fillMaxWidth(),label={Text("Satuan (pcs, akun, dll.)")},singleLine=true)
                                        Button(onClick={val q=itemStock.toIntOrNull()?:0;if(itemName.isBlank())toast("Nama barang wajib diisi.") else if(editStockId==null){val it=StockItem(System.currentTimeMillis(),nextItem(),itemName.trim(),q,itemUnit.ifBlank{"unit"});stockItems=stockItems+it;if(q>0)stockMoves=stockMoves+StockMove(System.currentTimeMillis(),it.code,it.name,"IN",q,"Stok awal",System.currentTimeMillis());persist();itemName="";itemStock="";itemUnit="unit";toast("Barang tersimpan")}else{stockItems=stockItems.map{if(it.id==editStockId)it.copy(name=itemName.trim(),unit=itemUnit.ifBlank{"unit"})else it};persist();editStockId=null;itemName="";itemStock="";toast("Barang diperbarui")}},modifier=Modifier.fillMaxWidth()){Text(if(editStockId==null)"SIMPAN BARANG" else "PERBARUI BARANG")}
                                        if(editStockId!=null)TextButton(onClick={editStockId=null;itemName="";itemStock=""}){Text("Batal edit")}
                                        Text("Daftar Barang",fontSize=18.sp,fontWeight=FontWeight.Bold,color=ink)
                                        stockItems.forEach{it->Card(Modifier.fillMaxWidth().clickable{selectedStock=it.id},colors=CardDefaults.cardColors(containerColor=surface)){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(it.name,fontWeight=FontWeight.Bold,color=ink);Text(it.code+" • "+it.stock+" "+it.unit,fontSize=11.sp,color=muted)};Icon(Icons.Default.ChevronRight,null,tint=primary)}}}
                                    }
                                }
                            }
                            3 -> {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                    Text(if(english)"Activity & Records" else "Catatan & Riwayat",fontSize=23.sp,fontWeight=FontWeight.Bold,color=ink)
                                    Text("Ringkasan Stok",fontSize=17.sp,fontWeight=FontWeight.Bold,color=ink)
                                    Card(colors=CardDefaults.cardColors(containerColor=surface)){Column(Modifier.fillMaxWidth().padding(14.dp)){Text(stockItems.size.toString()+" jenis barang",fontWeight=FontWeight.Bold,color=ink);Text(stockItems.sumOf{it.stock}.toString()+" total stok tersedia",color=muted,fontSize=12.sp)}}
                                    Text("Riwayat Pergerakan Stok",fontSize=17.sp,fontWeight=FontWeight.Bold,color=ink)
                                    if(stockMoves.isEmpty())Text("Belum ada pergerakan stok.",color=muted)
                                    stockMoves.sortedByDescending{it.createdAt}.forEach{m->Card(colors=CardDefaults.cardColors(containerColor=surface)){Column(Modifier.fillMaxWidth().padding(11.dp)){Text(m.code+" • "+m.name,fontWeight=FontWeight.Bold,color=ink);Text((if(m.type=="IN")"Barang masuk +" else "Barang keluar −")+m.quantity+" • "+m.note,fontSize=11.sp,color=muted);Text(date(m.createdAt),fontSize=10.sp,color=muted)}}}
                                    Text("Riwayat Uang",fontSize=17.sp,fontWeight=FontWeight.Bold,color=ink)
                                    transactions.sortedByDescending{it.createdAt}.forEach{tx->Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(tx.title,color=ink,fontWeight=FontWeight.SemiBold);Text(date(tx.createdAt),fontSize=10.sp,color=muted)};Text((if(tx.income)"+" else "-")+money(tx.amount),color=if(tx.income)JBGreen else JBRed,fontWeight=FontWeight.Bold)};Divider(color=muted.copy(alpha=.2f))}
                                    OutlinedButton(onClick={clearHistory=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=JBRed)){Text("BERSIHKAN SEMUA RIWAYAT")}
                                }
                            }
                            else -> {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                    Text(if(english)"Settings" else "Pengaturan",fontSize=23.sp,fontWeight=FontWeight.Bold,color=ink)
                                    Text("JB Jack (JBJ) • Versi 1.0.3",color=muted)
                                    Text("Create By : Avai d Erlangga",color=ink,fontWeight=FontWeight.SemiBold)
                                    Text(if(english)"Language" else "Bahasa aplikasi",fontWeight=FontWeight.Bold,color=ink)
                                    SettingRow("Indonesia / English",if(english)"English" else "Indonesia",surface,ink,muted,radius){english=!english;prefs.edit().putBoolean("english",english).apply()}
                                    Text(if(english)"Color palette" else "Palet warna",fontWeight=FontWeight.Bold,color=ink)
                                    listOf("Biru • Es","Oranye • Putih","Hijau • Mint","Ungu • Lavender","Merah • Rose").forEachIndexed{i,label->SettingRow(label,if(palette==i)"✓ Dipilih" else "",surface,ink,muted,radius){palette=i;prefs.edit().putInt("palette",i).apply()}}
                                    Text(if(english)"Typography" else "Tipografi",fontWeight=FontWeight.Bold,color=ink)
                                    listOf("Sans","Serif","Mono").forEach{f->SettingRow(f,if(font==f)"✓" else "",surface,ink,muted,radius){font=f;prefs.edit().putString("font",font).apply()}}
                                    Text(if(english)"Appearance" else "Tampilan",fontWeight=FontWeight.Bold,color=ink)
                                    SettingRow("Mode gelap",if(dark)"ON" else "OFF",surface,ink,muted,radius){dark=!dark;prefs.edit().putBoolean("dark",dark).apply()}
                                    listOf("Original","Simpel","Elegant","PixelUI","Cute").forEach{s->SettingRow("Gaya: "+s,if(uiStyle==s)"✓" else "",surface,ink,muted,radius){uiStyle=s;prefs.edit().putString("ui_style",uiStyle).apply()}}
                                    Text(if(english)"Data & Support" else "Data & Bantuan",fontWeight=FontWeight.Bold,color=ink)
                                    Button(onClick={
                                        val backup=JSONObject().put("accounts",JSONArray().apply{accounts.forEach{put(JSONObject().put("code",it.code).put("name",it.name).put("game",it.game).put("login",it.login).put("password",it.password).put("sold",it.sold))}}).put("transactions",JSONArray().apply{transactions.forEach{put(JSONObject().put("id",it.id).put("title",it.title).put("amount",it.amount).put("income",it.income).put("createdAt",it.createdAt))}}).put("stock_items",JSONArray().apply{stockItems.forEach{put(JSONObject().put("id",it.id).put("code",it.code).put("name",it.name).put("stock",it.stock).put("unit",it.unit))}}).put("stock_moves",JSONArray().apply{stockMoves.forEach{put(JSONObject().put("id",it.id).put("code",it.code).put("name",it.name).put("type",it.type).put("quantity",it.quantity).put("note",it.note).put("createdAt",it.createdAt))}}).put("balance",balance).toString(2)
                                        val send=Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_SUBJECT,"JBJ Backup").putExtra(Intent.EXTRA_TEXT,backup)
                                        startActivity(Intent.createChooser(send,"Ekspor cadangan data"))
                                    },modifier=Modifier.fillMaxWidth()){Text(if(english)"EXPORT / BACKUP DATA" else "EKSPOR / CADANGAN DATA")}
                                    OutlinedButton(onClick={
                                        val sub=android.net.Uri.encode("Masukan - JB Jack")
                                        val body=android.net.Uri.encode("Halo tim JB Jack,\n\nJenis masukan: Laporan Bug / Permintaan Fitur\nDetail:\n\nVersi: 1.0.3\nPerangkat: "+android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL+"\nAndroid: "+android.os.Build.VERSION.RELEASE)
                                        val intent=Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:imjacknotjek@gmail.com?subject="+sub+"&body="+body))
                                        try{startActivity(Intent.createChooser(intent,"Kirim masukan"))}catch(_:Exception){toast("Aplikasi email tidak tersedia")}
                                    },modifier=Modifier.fillMaxWidth()){Text(if(english)"REPORT BUG / REQUEST FEATURE" else "LAPOR BUG / REQUEST FITUR")}
                                    Text("Data disimpan secara lokal di perangkat.",fontSize=11.sp,color=muted)
                                    Text("Package: com.jackmiller.jbjack",fontSize=10.sp,color=muted)
                                }
                            }
                        }
                    }
                }
            }
            editingAddLabel?.let { target ->
                AlertDialog(
                    onDismissRequest={editingAddLabel=null},
                    title={Text(if(target=="item")"Edit teks Tambah Barang" else "Edit teks Tambah Akun")},
                    text={OutlinedTextField(value=labelDraft,onValueChange={labelDraft=it},singleLine=true,modifier=Modifier.fillMaxWidth(),label={Text("Teks tombol")})},
                    confirmButton={TextButton(onClick={
                        val value=labelDraft.trim()
                        if(value.isNotEmpty()) {
                            if(target=="item") { addItemLabel=value; prefs.edit().putString("add_item_label",value).apply() }
                            else { addAccountLabel=value; prefs.edit().putString("add_account_label",value).apply() }
                        }
                        editingAddLabel=null
                    }){Text("SIMPAN")}},
                    dismissButton={TextButton(onClick={editingAddLabel=null}){Text("BATAL")}}
                )
            }
            selectedAccount?.let{code->
                val a=accounts.firstOrNull{it.code==code}
                var revealAccountPassword by remember(code){mutableStateOf(false)}
                if(a!=null)AlertDialog(
                    onDismissRequest={selectedAccount=null},
                    title={Text(a.name)},
                    text={
                        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            Text("Kode: "+a.code+"\\nGame: "+a.game+"\\nLogin: "+a.login)
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text("Password: "+if(a.password.isBlank())"(kosong)" else if(revealAccountPassword)a.password else "••••••••",modifier=Modifier.weight(1f))
                                IconButton(onClick={revealAccountPassword=!revealAccountPassword},enabled=a.password.isNotBlank()) {
                                    Icon(if(revealAccountPassword)Icons.Default.VisibilityOff else Icons.Default.Visibility,contentDescription=if(revealAccountPassword)"Sembunyikan sandi" else "Lihat sandi")
                                }
                            }
                            Text("Status: "+if(a.sold)"SOLD" else "READY")
                        }
                    },
                    confirmButton={TextButton(onClick={accountName=a.name;game=a.game;login=a.login;password=a.password;editCode=a.code;selectedAccount=null;formType="account";tab=2}){Text("EDIT DATA")}},
                    dismissButton={Row{
                        TextButton(onClick={accounts=accounts.map{if(it.code==code)it.copy(sold=!it.sold)else it};persist();selectedAccount=null}){Text(if(a.sold)"UBAH KE READY" else "UBAH KE SOLD")}
                        TextButton(onClick={deleteAccount=true}){Text("HAPUS",color=JBRed)}
                    }}
                )
            }
            if(deleteAccount)AlertDialog(onDismissRequest={deleteAccount=false},title={Text("Hapus akun?")},text={Text("Data akun akan dihapus dari perangkat.")},confirmButton={TextButton(onClick={accounts=accounts.filterNot{it.code==selectedAccount};persist();deleteAccount=false;selectedAccount=null}){Text("HAPUS",color=JBRed)}},dismissButton={TextButton(onClick={deleteAccount=false}){Text("BATAL")}})
            selectedStock?.let{id->
                val item=stockItems.firstOrNull{it.id==id}
                if(item!=null){
                    var qty by remember(id){mutableStateOf("")}
                    var note by remember(id){mutableStateOf("")}
                    AlertDialog(onDismissRequest={selectedStock=null},title={Text(item.name)},text={Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Text(item.code+" • Stok: "+item.stock+" "+item.unit);OutlinedTextField(qty,{qty=it.filter(Char::isDigit)},label={Text("Jumlah pergerakan")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true);OutlinedTextField(note,{note=it},label={Text("Keterangan")},singleLine=true)}},confirmButton={Row{
                        TextButton(onClick={val n=qty.toIntOrNull();if(n!=null&&n>0){stockItems=stockItems.map{if(it.id==id)it.copy(stock=it.stock+n)else it};stockMoves=stockMoves+StockMove(System.currentTimeMillis(),item.code,item.name,"IN",n,note,System.currentTimeMillis());persist();selectedStock=null}else toast("Masukkan jumlah yang benar.")}){Text("STOK MASUK",color=JBGreen)}
                        TextButton(onClick={val n=qty.toIntOrNull();if(n!=null&&n>0&&n<=item.stock){stockItems=stockItems.map{if(it.id==id)it.copy(stock=it.stock-n)else it};stockMoves=stockMoves+StockMove(System.currentTimeMillis(),item.code,item.name,"OUT",n,note,System.currentTimeMillis());persist();selectedStock=null}else toast("Jumlah tidak valid / stok kurang.")}){Text("STOK KELUAR",color=JBRed)}
                    }},dismissButton={Row{TextButton(onClick={itemName=item.name;itemStock=item.stock.toString();itemUnit=item.unit;editStockId=item.id;formType="item";selectedStock=null;tab=2}){Text("EDIT")};TextButton(onClick={deleteStock=true}){Text("HAPUS",color=JBRed)}}})
                }
            }
            if(deleteStock)AlertDialog(onDismissRequest={deleteStock=false},title={Text("Hapus barang?")},text={Text("Riwayat pergerakannya tetap disimpan.")},confirmButton={TextButton(onClick={stockItems=stockItems.filterNot{it.id==selectedStock};persist();deleteStock=false;selectedStock=null}){Text("HAPUS",color=JBRed)}},dismissButton={TextButton(onClick={deleteStock=false}){Text("BATAL")}})
            if(clearHistory)AlertDialog(onDismissRequest={clearHistory=false},title={Text("Bersihkan semua riwayat?")},text={Text("Riwayat uang dan stok dihapus. Saldo, akun, dan jumlah stok saat ini tetap dipertahankan.")},confirmButton={TextButton(onClick={transactions=emptyList();stockMoves=emptyList();persist();clearHistory=false;toast("Riwayat berhasil dibersihkan.")}){Text("BERSIHKAN",color=JBRed)}},dismissButton={TextButton(onClick={clearHistory=false}){Text("BATAL")}})
        }
    }
}

@Composable
private fun SettingRow(title:String,value:String,surface:Color,ink:Color,muted:Color,radius:Int,onClick:()->Unit){
    Card(onClick=onClick,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(radius.dp),colors=CardDefaults.cardColors(containerColor=surface),border=BorderStroke(1.dp,muted.copy(alpha=.22f))){
        Row(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
            Text(title,modifier=Modifier.weight(1f),color=ink,fontWeight=FontWeight.SemiBold,fontSize=13.sp)
            Text(value,color=muted,fontSize=11.sp)
            Icon(Icons.Default.ChevronRight,null,tint=muted)
        }
    }
}
private fun readAccounts(raw:String):List<Account> = try{val a=JSONArray(raw);(0 until a.length()).map{a.getJSONObject(it).let{j->Account(j.optString("code"),j.optString("name"),j.optString("game"),j.optString("login"),j.optString("password"),j.optBoolean("sold"))}}}catch(_:Exception){emptyList()}
private fun readTransactions(raw:String):List<MoneyEntry> = try{val a=JSONArray(raw);(0 until a.length()).map{a.getJSONObject(it).let{j->MoneyEntry(j.optLong("id"),j.optString("title"),j.optLong("amount"),j.optBoolean("income"),j.optLong("createdAt"))}}}catch(_:Exception){emptyList()}
private fun readStockItems(raw:String):List<StockItem> = try{val a=JSONArray(raw);(0 until a.length()).map{a.getJSONObject(it).let{j->StockItem(j.optLong("id"),j.optString("code"),j.optString("name"),j.optInt("stock"),j.optString("unit","unit"))}}}catch(_:Exception){emptyList()}
private fun readStockMoves(raw:String):List<StockMove> = try{val a=JSONArray(raw);(0 until a.length()).map{a.getJSONObject(it).let{j->StockMove(j.optLong("id"),j.optString("code"),j.optString("name"),j.optString("type"),j.optInt("quantity"),j.optString("note"),j.optLong("createdAt"))}}}catch(_:Exception){emptyList()}
