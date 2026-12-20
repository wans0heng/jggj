package net.zxgl.testserver

class CSCharacterDelete {
    val messageId:Int=30205
    private var idValue=0L
    var hasId=false; private set
    var Id:Long get()=idValue; set(v){idValue=v;hasId=true}
    val isInitialized:Boolean get()=hasId
    val serializedSize:Int get()=ProtoWireRuntime.Writer().also{if(hasId)it.int64(1,idValue)}.position
    fun toByteArray():ByteArray{check(isInitialized);return ProtoWireRuntime.Writer().also{if(hasId)it.int64(1,idValue)}.toByteArray()}
    internal fun mergeFrom(r:ProtoWireRuntime.Reader){while(true)when(r.readTag()?:break){8L->{idValue=r.readInt64();hasId=true};else->{}};check(isInitialized)}
    fun clearSerializedSize(){}
    fun reset(){hasId=false}
    companion object{fun parseFrom(b:ByteArray)=CSCharacterDelete().also{it.mergeFrom(ProtoWireRuntime.Reader(b))}}
}