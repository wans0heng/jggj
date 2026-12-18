package net.zxgl.testserver

class CSCharacterCreate {
    val messageId:Int=30203
    private var nameValue=""
    private var characterSnValue=0
    private var characterDiyValue:DCharacterDiy?=null
    private var faceIdValue=0
    private var hairIdValue=0
    var hasName=false; private set
    var hasCharacterSn=false; private set
    var hasCharacterDiy=false; private set
    var hasFaceId=false; private set
    var hasHairId=false; private set
    var Name:String get()=nameValue; set(v){nameValue=v;hasName=true}
    var CharacterSn:Int get()=characterSnValue; set(v){characterSnValue=v;hasCharacterSn=true}
    var CharacterDiy:DCharacterDiy? get()=characterDiyValue; set(v){characterDiyValue=v;hasCharacterDiy=true}
    var FaceId:Int get()=faceIdValue; set(v){faceIdValue=v;hasFaceId=true}
    var HairId:Int get()=hairIdValue; set(v){hairIdValue=v;hasHairId=true}
    val isInitialized:Boolean get()=true
    val serializedSize:Int get()=ProtoWireRuntime.Writer().also{writeTo(it)}.position
    private fun writeTo(w:ProtoWireRuntime.Writer){
        if(hasName)w.string(1,nameValue)
        if(hasCharacterSn)w.int32(2,characterSnValue)
        if(hasCharacterDiy){val b=characterDiyValue!!.toByteArray();w.messageHeader(3,b.size);w.raw(b)}
        if(hasFaceId)w.int32(4,faceIdValue)
        if(hasHairId)w.int32(5,hairIdValue)
    }
    fun toByteArray()=ProtoWireRuntime.Writer().also{writeTo(it)}.toByteArray()
    internal fun mergeFrom(r:ProtoWireRuntime.Reader){while(true)when(r.readTag()?:return){
        10L->{nameValue=r.readString();hasName=true}
        16L->{characterSnValue=r.readInt32();hasCharacterSn=true}
        26L->{hasCharacterDiy=true;val n=r.pushLimit(r.readRawVarint32().toInt());val m=DCharacterDiy();m.mergeFrom(r);r.popLimit(n);characterDiyValue=m}
        32L->{faceIdValue=r.readInt32();hasFaceId=true}
        40L->{hairIdValue=r.readInt32();hasHairId=true}
        else->{}
    }}
    fun clearSerializedSize(){characterDiyValue?.clearSerializedSize()}
    fun reset(){hasName=false;hasCharacterSn=false;hasCharacterDiy=false;hasFaceId=false;hasHairId=false}
    companion object{fun parseFrom(b:ByteArray)=CSCharacterCreate().also{it.mergeFrom(ProtoWireRuntime.Reader(b))}}
}