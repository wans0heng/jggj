package net.zxgl.testserver

class SCCharacterCreate {
    val messageId:Int=30204
    private var resultValue=0
    private var characterValue:DCharacter?=null
    var hasResult=false; private set
    var hasCharacter=false; private set
    var Result:Int get()=resultValue; set(v){resultValue=v;hasResult=true}
    var Character:DCharacter? get()=characterValue; set(v){characterValue=v;hasCharacter=true}
    val isInitialized:Boolean get()=hasResult
    val serializedSize:Int get()=ProtoWireRuntime.Writer().also{writeTo(it)}.position
    private fun writeTo(w:ProtoWireRuntime.Writer){if(hasResult)w.int32(1,resultValue);if(hasCharacter){val b=characterValue!!.toByteArray();w.messageHeader(2,b.size);w.raw(b)}}
    fun toByteArray():ByteArray{check(isInitialized);return ProtoWireRuntime.Writer().also{writeTo(it)}.toByteArray()}
    internal fun mergeFrom(r:ProtoWireRuntime.Reader){while(true)when(r.readTag()?:break){
        8L->{resultValue=r.readInt32();hasResult=true}
        18L->{hasCharacter=true;val n=r.pushLimit(r.readRawVarint32().toInt());val m=DCharacter();m.mergeFrom(r);r.popLimit(n);characterValue=m}
        else->{}
    };check(isInitialized)}
    fun clearSerializedSize(){characterValue?.clearSerializedSize()}
    fun reset(){hasResult=false;hasCharacter=false}
    companion object{fun parseFrom(b:ByteArray)=SCCharacterCreate().also{it.mergeFrom(ProtoWireRuntime.Reader(b))}}
}