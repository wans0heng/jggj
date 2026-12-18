package net.zxgl.testserver

class SCCharacterDelete {
    val messageId:Int=30206
    private var resultValue=0;private var idValue=0L;private var surviveTimeValue=0L
    var hasResult=false;private set
    var hasId=false;private set
    var hasSurviveTime=false;private set
    var Result:Int get()=resultValue;set(v){resultValue=v;hasResult=true}
    var Id:Long get()=idValue;set(v){idValue=v;hasId=true}
    var SurviveTime:Long get()=surviveTimeValue;set(v){surviveTimeValue=v;hasSurviveTime=true}
    val isInitialized:Boolean get()=hasResult
    val serializedSize:Int get()=ProtoWireRuntime.Writer().also{writeTo(it)}.position
    private fun writeTo(w:ProtoWireRuntime.Writer){if(hasResult)w.int32(1,resultValue);if(hasId)w.int64(2,idValue);if(hasSurviveTime)w.int64(3,surviveTimeValue)}
    fun toByteArray():ByteArray{check(isInitialized);return ProtoWireRuntime.Writer().also{writeTo(it)}.toByteArray()}
    internal fun mergeFrom(r:ProtoWireRuntime.Reader){while(true)when(r.readTag()?:break){8L->{resultValue=r.readInt32();hasResult=true};16L->{idValue=r.readInt64();hasId=true};24L->{surviveTimeValue=r.readInt64();hasSurviveTime=true};else->{}};check(isInitialized)}
    fun clearSerializedSize(){}
    fun reset(){hasResult=false;hasId=false;hasSurviveTime=false}
    companion object{fun parseFrom(b:ByteArray)=SCCharacterDelete().also{it.mergeFrom(ProtoWireRuntime.Reader(b))}}
}