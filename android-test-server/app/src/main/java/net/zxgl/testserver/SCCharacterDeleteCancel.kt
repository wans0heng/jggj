package net.zxgl.testserver

class SCCharacterDeleteCancel {
    val messageId:Int=30226
    private var roleIdValue=0L;private var resultValue=0
    var hasRoleId=false;private set
    var hasResult=false;private set
    var RoleId:Long get()=roleIdValue;set(v){roleIdValue=v;hasRoleId=true}
    var Result:Int get()=resultValue;set(v){resultValue=v;hasResult=true}
    val isInitialized:Boolean get()=true
    val serializedSize:Int get()=ProtoWireRuntime.Writer().also{if(hasRoleId)it.int64(1,roleIdValue);if(hasResult)it.int32(2,resultValue)}.position
    fun toByteArray()=ProtoWireRuntime.Writer().also{if(hasRoleId)it.int64(1,roleIdValue);if(hasResult)it.int32(2,resultValue)}.toByteArray()
    internal fun mergeFrom(r:ProtoWireRuntime.Reader){while(true)when(r.readTag()?:return){8L->{roleIdValue=r.readInt64();hasRoleId=true};16L->{resultValue=r.readInt32();hasResult=true};else->{}}}
    fun clearSerializedSize(){}
    fun reset(){hasRoleId=false;hasResult=false}
    companion object{fun parseFrom(b:ByteArray)=SCCharacterDeleteCancel().also{it.mergeFrom(ProtoWireRuntime.Reader(b))}}
}