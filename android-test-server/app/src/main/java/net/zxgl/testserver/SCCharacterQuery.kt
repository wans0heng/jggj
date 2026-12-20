package net.zxgl.testserver

/** Port of ZxProtocol/Messages/SCCharacterQuery.cs. */
class SCCharacterQuery {
    val messageId:Int=30202
    private var charactersValue:MutableList<DCharacter>?=null
    var CharactersList:MutableList<DCharacter>?
        get()=charactersValue
        set(value){charactersValue=value}
    val isInitialized:Boolean get()=true
    val serializedSize:Int get()=encodedSize()

    private fun writeTo(w:ProtoWireRuntime.Writer) {
        charactersValue?.forEach {
            val bytes=it.toByteArray()
            w.messageHeader(1,bytes.size)
            w.raw(bytes)
        }
    }
    private fun encodedSize()=ProtoWireRuntime.Writer().also{writeTo(it)}.position
    fun toByteArray()=ProtoWireRuntime.Writer().also{writeTo(it)}.toByteArray()

    internal fun mergeFrom(reader:ProtoWireRuntime.Reader) {
        while(true) when(reader.readTag()?:return) {
            10L->{
                if(charactersValue==null)charactersValue=mutableListOf()
                val old=reader.pushLimit(reader.readRawVarint32().toInt())
                val character=DCharacter()
                character.mergeFrom(reader)
                reader.popLimit(old)
                charactersValue!!.add(character)
            }
            else->{/* Source switch has no default: consume only the tag. */}
        }
    }
    fun clearSerializedSize(){charactersValue?.forEach{it.clearSerializedSize()}}
    fun reset(){charactersValue=null}

    companion object {
        fun parseFrom(bytes:ByteArray)=SCCharacterQuery().also{it.mergeFrom(ProtoWireRuntime.Reader(bytes))}
    }
}
