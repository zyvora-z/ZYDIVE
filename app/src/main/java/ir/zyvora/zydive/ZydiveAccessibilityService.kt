package ir.zyvora.zydive
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
class ZydiveAccessibilityService:AccessibilityService(){
 override fun onServiceConnected(){super.onServiceConnected();instance=this}
 override fun onAccessibilityEvent(event:AccessibilityEvent?){}
 override fun onInterrupt(){}
 override fun onDestroy(){if(instance===this)instance=null;super.onDestroy()}
 private fun collect(n:AccessibilityNodeInfo?,out:MutableList<String>,depth:Int=0){if(n==null||depth>25||out.size>120)return;n.text?.toString()?.trim()?.takeIf{it.isNotBlank()}?.let{out.add(it)};n.contentDescription?.toString()?.trim()?.takeIf{it.isNotBlank()}?.let{out.add(it)};for(i in 0 until n.childCount)collect(n.getChild(i),out,depth+1)}
 private fun clickNode(n:AccessibilityNodeInfo?,target:String,depth:Int):Boolean{if(n==null||depth>25)return false;if((n.text?.toString()?.contains(target,true)==true||n.contentDescription?.toString()?.contains(target,true)==true)&&n.isClickable)return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);for(i in 0 until n.childCount)if(clickNode(n.getChild(i),target,depth+1))return true;return false}
 companion object{
 @Volatile private var instance:ZydiveAccessibilityService?=null
 fun readText():String{val s=instance?:return "";val a=mutableListOf<String>();s.collect(s.rootInActiveWindow,a);return a.distinct().take(80).joinToString("\n")}
 fun click(t:String):Boolean{val s=instance?:return false;return s.clickNode(s.rootInActiveWindow,t,0)}
 fun back():Boolean=instance?.performGlobalAction(GLOBAL_ACTION_BACK)?:false
 fun home():Boolean=instance?.performGlobalAction(GLOBAL_ACTION_HOME)?:false
 }
}