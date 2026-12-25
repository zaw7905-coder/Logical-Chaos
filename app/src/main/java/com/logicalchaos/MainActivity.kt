package com.logicalchaos
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Spell(val name:String,val recipe:String)
val spellList=listOf(Spell("Cold Snap","QQQ"),Spell("Ghost Walk","QQW"),Spell("Ice Wall","QQE"),Spell("EMP","WWW"),Spell("Tornado","WWQ"),Spell("Alacrity","WWE"),Spell("Sun Strike","EEE"),Spell("Forge Spirit","EEQ"),Spell("Chaos Meteor","EEW"),Spell("Deafening Blast","QWE"))
val sfList=listOf("Z · Eul's","R · Requiem","Q · Ближняя","W · Средняя","E · Дальняя")
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{Trainer()}}}
@Composable fun Trainer(){
 var hero by remember{mutableStateOf("Invoker")}; var mode by remember{mutableStateOf("Chaos")}; var level by remember{mutableStateOf("Mid")}
 var spell by remember{mutableStateOf(spellList.random())}; var input by remember{mutableStateOf("")}; var order by remember{mutableStateOf(sfList.shuffled())}
 var step by remember{mutableIntStateOf(0)}; var score by remember{mutableIntStateOf(0)}; var errors by remember{mutableIntStateOf(0)}
 var active by remember{mutableStateOf(false)}; var note by remember{mutableStateOf("Нажми СТАРТ")}
 var draft by remember{mutableStateOf("")}; var build by remember{mutableStateOf(listOf<String>())}
 val pink=Color(0xFFFF4FA3); val cyan=Color(0xFF46D9E8); val panel=Color(0xFF20202C)
 fun start(){active=true;input="";step=0;if(hero=="Invoker")spell=spellList.random() else order=sfList.shuffled();note="Выполняй последовательность"}
 fun press(k:String){
  if(!active)return
  if(hero=="Invoker"){
   if(input.length<3){val next=input+k;if(spell.recipe.startsWith(next)){input=next;note=if(input.length==3)"Орбы готовы. Нажми R (Invoke)" else "Верно: "+next}else{errors++;input="";note="Ошибка. Начни комбинацию заново."}}
   else if(k=="R"){score++;note="Заклинание вызвано!";start()}else{errors++;note="Нажми R для Invoke"}
  }else{if(k==order[step].substringBefore(" ·")){step++;if(step==5){score++;start()}else note="Следующее: "+order[step]}else{errors++;note="Не та клавиша. Следующая: "+order[step]}}
 }
 MaterialTheme(colorScheme=darkColorScheme(primary=pink,secondary=cyan,background=Color(0xFF101018),surface=panel)){
 Column(Modifier.fillMaxSize().background(Color(0xFF101018)).padding(16.dp)){
 Text("LOGICAL CHAOS",color=Color.White,fontSize=27.sp);Text("DOTA 2 MECHANICS TRAINER",color=cyan,fontSize=11.sp);Spacer(Modifier.height(15.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("Invoker","Shadow Fiend").forEach{Choice(it,hero==it){hero=it;active=false;input="";step=0}}}
 Spacer(Modifier.height(8.dp));Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("Chaos","Build").forEach{Choice(it,mode==it){mode=it;active=false}}}
 Spacer(Modifier.height(8.dp));Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){(if(hero=="Invoker")listOf("Easy","Mid","Hard","Piano","EBLAN")else listOf("Easy","Mid","Hard","EBLAN")).forEach{Choice(it,level==it){level=it}}}
 Spacer(Modifier.height(14.dp))
 Card(Modifier.fillMaxWidth().weight(1f),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.fillMaxSize().padding(15.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
 if(mode=="Build"){Text("СВОЯ ПОСЛЕДОВАТЕЛЬНОСТЬ",color=cyan);OutlinedTextField(draft,{draft=it},label={Text("Действие / клавиша")});Button(onClick={if(draft.isNotBlank()){build=build+draft;draft=""}}){Text("Добавить")};build.forEachIndexed{i,v->Text((i+1).toString()+". "+v+"  ×",color=Color.White,modifier=Modifier.clickable{build=build.filterIndexed{n,_->n!=i}}.padding(5.dp))};Text("Нажми на шаг, чтобы удалить. Пока список хранится до закрытия приложения.",color=Color.Gray,fontSize=10.sp)}
 else {Text(if(hero=="Invoker")"INVOKER" else "SHADOW FIEND",color=cyan);Spacer(Modifier.height(18.dp));Text(if(!active)"ГОТОВ К ТРЕНИРОВКЕ" else if(hero=="Invoker")spell.name else order[step],color=Color.White,fontSize=25.sp);Spacer(Modifier.height(12.dp));if(hero=="Invoker"){Text("Рецепт: "+if(active)spell.recipe else "Q / W / E → R",color=pink,fontSize=20.sp);Text("Орбы: "+input,color=Color.White,fontSize=18.sp)}else Text("Шаг "+(if(active)step+1 else 0)+" / 5",color=pink,fontSize=20.sp);Spacer(Modifier.height(16.dp));Text(note,color=Color.LightGray);Spacer(Modifier.height(12.dp));if(!active)Button(onClick={start()}){Text("СТАРТ")}else Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){(if(hero=="Invoker")listOf("Q","W","E","R")else listOf("Z","R","Q","W","E")).forEach{k->Button(onClick={press(k)},contentPadding=PaddingValues(horizontal=12.dp,vertical=10.dp)){Text(k)}}}}
 Spacer(Modifier.height(18.dp));Text("УСПЕХИ  "+score+"       ОШИБКИ  "+errors,color=cyan)
 }}
 Spacer(Modifier.height(8.dp));Text("Ранний прототип. Не связан с Valve или Dota 2.",color=Color.Gray,fontSize=10.sp)
 }}
}
@Composable fun Choice(label:String,selected:Boolean,onClick:()->Unit){Surface(color=if(selected)Color(0xFFFF4FA3)else Color(0xFF292938),shape=RoundedCornerShape(10.dp),modifier=Modifier.clickable{onClick()}){Text(label,color=Color.White,fontSize=12.sp,modifier=Modifier.padding(horizontal=10.dp,vertical=8.dp))}}
