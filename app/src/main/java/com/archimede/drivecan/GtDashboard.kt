package com.archimede.drivecan

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.*

private val GtRed=Color(GtPalette.ACCENT)
private val GtSteel=Color(GtPalette.SECONDARY)
private val GtAmber=Color(GtPalette.AMBER)
private val GtWhite=Color(GtPalette.TEXT)
private val GtBlack=Color(GtPalette.NIGHT)

/** Exact approved original. Crop ONLY decorative artwork; never render example readings or status. */
internal class GtArt(private val images: Map<String,ImageBitmap>) {
    fun image(key:String):ImageBitmap = images.getValue(key)
}
@Composable internal fun rememberGtArt():GtArt {
    val context=LocalContext.current
    return remember(context) {
        val src=BitmapFactory.decodeResource(context.resources,R.drawable.drivecan_gt_reference,
            BitmapFactory.Options().apply { inScaled=false })
        val regions=mapOf(
            "title" to intArrayOf(17,58,209,94),
            "car" to intArrayOf(160,224,312,346),
            "oil" to intArrayOf(19,376,65,406),
            "air" to intArrayOf(174,376,216,405),
            "battery" to intArrayOf(330,376,367,405),
            "fuel" to intArrayOf(21,442,56,477),
            "instant" to intArrayOf(173,443,214,476),
            "average" to intArrayOf(329,443,369,475),
            "range" to intArrayOf(19,516,61,552),
            "odo" to intArrayOf(173,519,214,548),
            "speed" to intArrayOf(330,516,369,550)
        )
        GtArt(regions.mapValues { (_,a) ->
            val x=(a[0]*src.width/471);val y=(a[1]*src.height/836)
            val right=(a[2]*src.width/471);val bottom=(a[3]*src.height/836)
            Bitmap.createBitmap(src,x,y,right-x,bottom-y).asImageBitmap()
        })
    }
}
@Composable private fun Art(art:GtArt,key:String,modifier:Modifier=Modifier) {
    Image(bitmap=art.image(key),contentDescription=null,modifier=modifier,contentScale=ContentScale.Fit)
}
private fun Modifier.gtPanel(radius:Int=12,selected:Boolean=false,accent:Color=GtRed):Modifier {
    val shape=RoundedCornerShape(radius.dp)
    return this.clip(shape).background(Brush.verticalGradient(if(selected) listOf(Color(GtPalette.SELECTED_TOP),Color(0xFF47040D),Color(0xFF100104)) else listOf(Color(GtPalette.TILE_TOP),Color(0xFF141415),Color(GtPalette.NIGHT))))
        .drawBehind {
            val step=4.dp.toPx()
            var x=-size.height
            while(x<size.width){drawLine(Color.White.copy(alpha=.025f),Offset(x,size.height),Offset(x+size.height,0f),.65.dp.toPx());x+=step}
        }
        .border(1.dp,Brush.linearGradient(listOf(Color(0xFFD8D8DB),Color(0xFF515157),accent)),shape)
}
@Composable internal fun GtHeader(art:GtArt,settingsSelected:Boolean,onSettings:()->Unit) {
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).gtPanel(14).padding(horizontal=7.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
            Art(art,"title",Modifier.weight(1.05f).height(32.dp))
            Box(Modifier.padding(horizontal=5.dp).width(1.dp).height(25.dp).background(GtSteel.copy(alpha=.45f)))
            Text("Dati veicolo • OBD / CAN",Modifier.weight(1f),fontSize=16.sp,color=GtWhite,maxLines=2)
            Box(Modifier.size(48.dp).semantics { contentDescription = "Impostazioni" }.clickable(role=Role.Button,onClick=onSettings),contentAlignment=Alignment.Center) {
                GtGlyph("gear",if(settingsSelected) GtRed else GtSteel,Modifier.size(28.dp))
            }
        }
    }
}
private fun measure(m:Measurement?,decimals:Int=0):String = m?.value?.takeIf{it.isFinite()}?.let{
    String.format(Locale.ITALY,"%,.${decimals}f",it)
} ?: "—"

@Composable internal fun GtDashboard(art:GtArt,valid:Map<String,Measurement?>,canState:String,obdState:String,onStatus:()->Unit,onTile:()->Unit,modifier:Modifier=Modifier) {
    val rpm=valid["Giri motore"]
    val coolant=valid["Temperatura refrigerante"]
    val speed=valid["Velocità veicolo"]
    // The dashboard receives a bounded viewport after header, dock and system insets.
    // Allocate the remaining height rather than scrolling or assuming a QS8 density.
    Column(modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
    BoxWithConstraints(Modifier.fillMaxWidth().weight(.54f)) {
        val w=minOf(maxWidth,maxHeight/.55f)
        Box(Modifier.align(Alignment.Center).width(w).height(w*.55f).background(Brush.verticalGradient(listOf(GtBlack,Color(0xFF0E0E10),GtBlack)))) {
            Canvas(Modifier.matchParentSize()) {
                val center=Offset(size.width*.5f,size.height*.52f)
                drawLine(GtRed.copy(alpha=.12f),center,Offset(0f,size.height),22.dp.toPx())
                drawLine(GtRed.copy(alpha=.12f),center,Offset(size.width,size.height),22.dp.toPx())
                drawLine(GtRed,center,Offset(size.width*.05f,size.height),1.5.dp.toPx())
                drawLine(GtRed,center,Offset(size.width*.95f,size.height),1.5.dp.toPx())
                drawLine(GtRed.copy(alpha=.65f),Offset(size.width*.38f,size.height*.39f),Offset(size.width*.62f,size.height*.39f),1.dp.toPx())
            }
            GtGauge(rpm,0.0,8000.0,false,Modifier.align(Alignment.TopStart).padding(top=w*.04f).width(w*.355f).aspectRatio(1f))
            GtGauge(coolant,50.0,130.0,true,Modifier.align(Alignment.TopEnd).padding(top=w*.04f).width(w*.355f).aspectRatio(1f))
            Column(Modifier.align(Alignment.TopCenter).padding(top=w*.035f),horizontalAlignment=Alignment.CenterHorizontally) {
                Text(measure(speed),fontSize=(w.value*.14f).coerceIn(34f,76f).sp,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,color=GtWhite,maxLines=1)
                Text("km/h",fontSize=(w.value*.034f).coerceIn(14f,22f).sp,fontWeight=FontWeight.Bold,fontStyle=FontStyle.Italic,color=GtWhite)
            }
            Art(art,"car",Modifier.align(Alignment.BottomCenter).width(w*.34f).height(w*.27f))
        }
    }
    val tiles=listOf(
        Tile("oil","Temp. olio","Temperatura olio","°C"),
        Tile("air","Temp. aria","Temperatura esterna","°C"),
        Tile("battery","Tensione","Tensione modulo","V",1),
        Tile("fuel","Carburante","Livello carburante","%"),
        Tile("instant","Consumo ist.","Consumo istantaneo","l/100 km",1),
        Tile("average","Consumo medio","Consumo medio","l/100 km",1),
        Tile("range","Autonomia","Autonomia","km"),
        Tile("odo","Chilometraggio","ODO totale","km"),
        Tile("speed","Velocità media","Velocità media","km/h")
    )
    Column(Modifier.fillMaxWidth().weight(.46f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        tiles.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                row.forEach { tile -> GtTile(art,tile,valid[tile.key],Modifier.weight(1f).fillMaxHeight(),onTile) }
            }
        }
    }
    Row(Modifier.fillMaxWidth().gtPanel(12,accent=GtAmber).clickable(role=Role.Button,onClick=onStatus).padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Canvas(Modifier.size(31.dp)) {
            drawCircle(GtAmber.copy(alpha=.13f));drawCircle(GtAmber,style=Stroke(1.5.dp.toPx()))
            drawLine(GtAmber,Offset(size.width*.5f,size.height*.23f),Offset(size.width*.5f,size.height*.60f),2.5.dp.toPx(),StrokeCap.Round)
            drawCircle(GtAmber,2.dp.toPx(),Offset(size.width*.5f,size.height*.76f))
        }
        Column(Modifier.weight(1f)) {
            Text("Stato veicolo",color=GtWhite,fontSize=17.sp,lineHeight=19.sp,fontWeight=FontWeight.Bold)
            Text("Diagnosi non verificata",color=GtAmber,fontSize=16.sp,lineHeight=19.sp)
            Text("CAN-BUS: "+canState+" • OBD-II: "+obdState,color=GtSteel,fontSize=14.sp,lineHeight=18.sp)
        }
        GtGlyph("chevron",GtSteel,Modifier.size(20.dp))
    }
    }
}
private data class Tile(val icon:String,val title:String,val key:String,val unit:String,val decimals:Int=0)
// Measure actual glyphs (including font scale), not estimated character counts.
private fun fitGtText(measurer:TextMeasurer,widthPx:Int,preferred:Float,minimum:Float,text:(Float)->AnnotatedString):Float {
    var candidate=preferred.coerceAtLeast(minimum)
    while(candidate>minimum) {
        if(measurer.measure(text(candidate),style=TextStyle(letterSpacing=0.sp),maxLines=1,softWrap=false).size.width<=widthPx) return candidate
        candidate=(candidate-.5f).coerceAtLeast(minimum)
    }
    return minimum
}
@Composable private fun GtTile(art:GtArt,tile:Tile,m:Measurement?,modifier:Modifier,onClick:()->Unit) {
    BoxWithConstraints(modifier.gtPanel(11).clickable(role=Role.Button,onClick=onClick)
        .padding(horizontal=5.dp,vertical=4.dp)) {
        val density=LocalDensity.current
        val measurer=rememberTextMeasurer()
        val iconSize=minOf(maxWidth.value*.24f,maxHeight.value*.68f,42f).coerceAtLeast(0f)
        val textWidth=(maxWidth.value-iconSize-4f).coerceAtLeast(1f)
        val widthPx=with(density){textWidth.dp.roundToPx()}
        val usableHeight=maxHeight.value/density.fontScale.coerceAtLeast(.1f)
        val reading=measure(m,tile.decimals)
        val fuel=tile.icon=="fuel"
        fun label(size:Float)=buildAnnotatedString {
            withStyle(SpanStyle(fontSize=size.sp)) { append(tile.title) }
        }
        fun readingText(size:Float)=buildAnnotatedString {
            withStyle(SpanStyle(fontWeight=FontWeight.Bold,fontSize=size.sp)) { append(reading) }
            append(" ")
            withStyle(SpanStyle(fontWeight=FontWeight.Normal,fontSize=(size*.64f).coerceAtLeast(12f).sp,color=GtSteel)) { append(tile.unit) }
        }
        val titleSize=fitGtText(measurer,widthPx,minOf(18f,usableHeight*.32f),12f,::label)
        val valueSize=fitGtText(measurer,widthPx,minOf(30f,usableHeight*(if(fuel).42f else .50f)),14f,::readingText)
        Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            Art(art,tile.icon,Modifier.size(iconSize.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(1.dp)) {
                Text(label(titleSize),color=GtWhite,style=TextStyle(letterSpacing=0.sp,lineHeight=(titleSize*1.12f).sp),
                    maxLines=2,softWrap=true,overflow=TextOverflow.Ellipsis)
                Text(readingText(valueSize),color=if(m!=null)GtWhite else GtSteel,style=TextStyle(letterSpacing=0.sp,lineHeight=(valueSize*1.12f).sp),
                    maxLines=1,softWrap=false,overflow=TextOverflow.Ellipsis)
                if(fuel) {
                    Row(horizontalArrangement=Arrangement.spacedBy(2.dp)) {
                        repeat(8){ i->Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(1.dp))
                            .background(if(m?.value?.let{it>=((i+1)*12.5)}==true)GtRed else Color(0xFF434346))) }
                    }
                }
            }
        }
    }
}
@Composable private fun GtGauge(m:Measurement?,min:Double,max:Double,temp:Boolean,modifier:Modifier) {
    BoxWithConstraints(modifier,contentAlignment=Alignment.Center) {
        val gaugeWidth=maxWidth.value
        Canvas(Modifier.matchParentSize()) {
            val s=size.minDimension
            val c=Offset(size.width/2,size.height/2)
            val r=s*.47f
            val sw=s*.022f
            drawCircle(Brush.radialGradient(listOf(Color(0xFF171719),GtBlack),center=c,radius=r),r,c)
            drawCircle(Brush.linearGradient(listOf(Color(0xFFE7E7EA),Color(0xFF535359),Color(0xFFBFC0C4),Color(0xFF363638))),r,c,style=Stroke(sw))
            drawCircle(Color(0xFF606064),r*.92f,c,style=Stroke(sw*.4f))
            val begin=if(temp)180f else 140f
            val sweep=if(temp)180f else 260f
            val arcR=r*.85f
            val rect=Offset(c.x-arcR,c.y-arcR)
            drawArc(GtSteel.copy(alpha=.5f),begin,sweep,false,rect,Size(arcR*2,arcR*2),style=Stroke(sw*.75f))
            drawArc(GtRed,begin+sweep*.82f,sweep*.18f,false,rect,Size(arcR*2,arcR*2),style=Stroke(sw*2))
            val steps=if(temp)8 else 32
            val native=drawContext.canvas.nativeCanvas
            val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply {color=android.graphics.Color.WHITE;textAlign=Paint.Align.CENTER;textSize=s*.079f;typeface=android.graphics.Typeface.DEFAULT_BOLD}
            for(i in 0..steps){
                val angle=(begin+sweep*i/steps)*Math.PI/180
                val major=if(temp)i%4==0 else i%4==0
                val inner=if(major)r*.72f else r*.80f
                val p1=Offset(c.x+(cos(angle)*inner).toFloat(),c.y+(sin(angle)*inner).toFloat())
                val p2=Offset(c.x+(cos(angle)*r*.91).toFloat(),c.y+(sin(angle)*r*.91).toFloat())
                drawLine(if(i>=steps*.82)GtRed else GtWhite,p1,p2,if(major)sw*.68f else sw*.3f,StrokeCap.Round)
                if(major){
                    val label=if(temp)(50+i*10).toString() else (i/4).toString()
                    val lr=r*.57f
                    native.drawText(label,c.x+(cos(angle)*lr).toFloat(),c.y+(sin(angle)*lr).toFloat()+s*.027f,paint)
                }
            }
            m?.value?.takeIf{it.isFinite()}?.let{value->
                val angle=(begin+sweep*((value-min)/(max-min)).coerceIn(0.0,1.0))*Math.PI/180
                val inner=r*.70f;val outer=r*.91f
                drawLine(GtRed.copy(alpha=.25f),Offset(c.x+(cos(angle)*inner).toFloat(),c.y+(sin(angle)*inner).toFloat()),Offset(c.x+(cos(angle)*outer).toFloat(),c.y+(sin(angle)*outer).toFloat()),sw*3,StrokeCap.Round)
                drawLine(GtRed,Offset(c.x+(cos(angle)*inner).toFloat(),c.y+(sin(angle)*inner).toFloat()),Offset(c.x+(cos(angle)*outer).toFloat(),c.y+(sin(angle)*outer).toFloat()),sw,StrokeCap.Round)
            }
        }
        Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.offset(y=(gaugeWidth*(if(temp).08f else .06f)).dp)) {
            Text(measure(m),fontSize=(gaugeWidth*.18f).coerceIn(14f,30f).sp,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,color=GtWhite,maxLines=1)
            Text(if(temp)"°C" else "RPM",color=GtSteel,fontSize=(gaugeWidth*.085f).coerceIn(12f,16f).sp)
        }
        if(!temp)Text("×1000",Modifier.align(Alignment.BottomCenter).padding(bottom=(gaugeWidth*.09f).dp),color=GtSteel,fontSize=(gaugeWidth*.07f).coerceIn(12f,14f).sp)
    }
}
@Composable internal fun GtDock(page:Int,onPage:(Int)->Unit) {
    val entries=listOf(Triple(0,"Dashboard","gauge"),Triple(2,"Dati live","list"),Triple(3,"Diagnosi","engine"),Triple(6,"Errori (DTC)","doc"),Triple(7,"Grafici","chart"))
    val active=if(page==1||page==4)3 else page
    Column(Modifier.fillMaxWidth().padding(horizontal=4.dp,vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().gtPanel(18).padding(4.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
            entries.forEach{(id,title,glyph)->
                val selected=id==active
                Column(Modifier.weight(1f).heightIn(min=63.dp).then(if(selected)Modifier.gtPanel(11,true) else Modifier).clickable(role=Role.Tab){onPage(id)}.padding(horizontal=2.dp,vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    GtGlyph(glyph,if(selected)GtWhite else GtSteel,Modifier.size(26.dp))
                    Text(title,color=GtWhite,fontSize=14.sp,fontWeight=if(selected)FontWeight.Bold else FontWeight.Medium,maxLines=2)
                }
            }
        }
        Row(Modifier.padding(top=4.dp).width(74.dp).height(3.dp)) {
            listOf(Color(0xFF008C45),Color.White,Color(0xFFCD212A)).forEach{Box(Modifier.weight(1f).fillMaxHeight().background(it))}
        }
    }
}
@Composable private fun GtGlyph(kind:String,color:Color,modifier:Modifier) {
    Canvas(modifier) {
        val w=size.width;val h=size.height;val stroke=w*.075f
        fun p(x:Float,y:Float)=Offset(w*x,h*y)
        fun line(x:Float,y:Float,a:Float,b:Float)=drawLine(color,p(x,y),p(a,b),stroke,StrokeCap.Round)
        fun outline(points:List<Pair<Float,Float>>,close:Boolean=false){
            val path=Path().apply {moveTo(points.first().first*w,points.first().second*h);points.drop(1).forEach{lineTo(it.first*w,it.second*h)};if(close)close()}
            drawPath(path,color,style=Stroke(stroke,cap=StrokeCap.Round,join=StrokeJoin.Round))
        }
        when(kind){
            "gauge"->{drawArc(color,140f,260f,false,p(.12f,.12f),Size(w*.76f,h*.76f),style=Stroke(stroke));line(.5f,.5f,.75f,.28f);drawCircle(color,w*.055f,p(.5f,.5f))}
            "list"->{for(i in 0..2){val y=.25f+i*.25f;drawCircle(color,w*.055f,p(.17f,y));line(.34f,y,.85f,y)}}
            "engine"->{outline(listOf(.1f to .38f,.25f to .38f,.35f to .23f,.65f to .23f,.76f to .35f,.86f to .35f,.86f to .73f,.70f to .73f,.61f to .83f,.34f to .83f,.22f to .68f,.1f to .68f),true);line(.03f,.42f,.03f,.64f);line(.43f,.11f,.62f,.11f);line(.95f,.42f,.95f,.66f)}
            "doc"->{outline(listOf(.23f to .10f,.62f to .10f,.78f to .28f,.78f to .90f,.23f to .90f),true);line(.35f,.40f,.65f,.40f);line(.35f,.55f,.65f,.55f);line(.35f,.70f,.57f,.70f)}
            "chart"->{line(.14f,.10f,.14f,.86f);line(.14f,.86f,.91f,.86f);outline(listOf(.22f to .67f,.44f to .43f,.59f to .55f,.85f to .25f));line(.70f,.25f,.85f,.25f);line(.85f,.25f,.85f,.40f)}
            "gear"->{
                val teeth=(0 until 8).flatMap { tooth ->
                    listOf(-.32, -.18, .18, .32).mapIndexed { i, offset ->
                        val a=(tooth+offset)*Math.PI/4
                        val r=if(i==1||i==2) .43f else .32f
                        (.5f+r*cos(a).toFloat()) to (.5f+r*sin(a).toFloat())
                    }
                }
                outline(teeth,true)
                drawCircle(color,w*.13f,p(.5f,.5f),style=Stroke(stroke))
            }
            else->{line(.32f,.18f,.68f,.50f);line(.68f,.50f,.32f,.82f)}
        }
    }
}
@Composable internal fun GtGraphs(history:Map<String,List<Measurement>>) {
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Grafici",fontSize=24.sp,color=GtWhite,fontWeight=FontWeight.Bold)
        Text("Campioni reali acquisiti durante questa apertura dell'app; non è un monitoraggio continuo.",color=GtSteel,fontSize=16.sp)
        if(history.isEmpty())Text("Nessun campione acquisito. Esegui una lettura dalle sorgenti.",Modifier.fillMaxWidth().gtPanel().padding(12.dp),color=GtAmber)
        history.toSortedMap().forEach{(key,raw)->
            val samples=raw.filter{it.quality==Quality.REAL&&it.value?.isFinite()==true&&it.timestampMs!=null}.sortedBy{it.timestampMs}
            if(samples.isNotEmpty()){
                Column(Modifier.fillMaxWidth().gtPanel().padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Text(key,color=GtWhite,fontWeight=FontWeight.Bold)
                    Text("${samples.size} campioni • ultimo: ${measure(samples.last(),1)} ${samples.last().unit}",color=GtSteel,fontSize=16.sp)
                    if(samples.size<2)Text("Servono almeno due letture per il grafico.",color=GtAmber,fontSize=16.sp)
                    else Canvas(Modifier.fillMaxWidth().height(100.dp)){
                        val min=samples.minOf{it.value!!};val max=samples.maxOf{it.value!!};val span=(max-min).coerceAtLeast(.001)
                        val t0=samples.first().timestampMs!!;val ts=(samples.last().timestampMs!!-t0).coerceAtLeast(1)
                        fun pos(m:Measurement)=Offset(((m.timestampMs!!-t0).toDouble()/ts*size.width).toFloat(),(size.height*.9-(m.value!!-min)/span*size.height*.8).toFloat())
                        samples.zipWithNext().forEach{(a,b)->drawLine(GtRed,pos(a),pos(b),2.dp.toPx(),StrokeCap.Round)}
                        samples.forEach{drawCircle(GtWhite,2.dp.toPx(),pos(it))}
                    }
                }
            }
        }
    }
}
