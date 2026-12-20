package net.zxgl.testserver

class CSCharacterDeleteCancel {
    val messageId:Int=30225
    private var roleIdValue=0L
    var hasRoleId=false;private set
    var RoleId:Long get()=roleIdValue;set(v){roleIdValue=v;hasRoleId=true}
    val isInitialized:Boolean get()=true
    val serializedSize:Int get()=ProtoWireRuntime.Writer().also{if(hasRoleId)it.int64(1,roleIdValue)}.position
    fun toByteArray()=ProtoWireRuntime.Writer().also{if(hasRoleId)it.int64(1,roleIdValue)}.toByteArray()
    internal fun mergeFrom(r:ProtoWireRuntime.Reader){while(true)when(r.readTag()?:return){8L->{roleIdValue=r.readInt64();hasRoleId=true};else->{}}}
    fun clearSerializedSize(){}
    fun reset(){hasRoleId=false}
    companion object{fun parseFrom(b:ByteArray)=CSCharacterDeleteCancel().also{it.mergeFrom(ProtoWireRuntime.Reader(b))}}
}