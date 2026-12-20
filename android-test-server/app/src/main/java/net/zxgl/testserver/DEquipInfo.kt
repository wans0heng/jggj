package net.zxgl.testserver

/** Port of ZxProtocol/Messages/DEquipInfo.cs. */
class DEquipInfo {
    private var qualityValue=0; private var equipScoreValue=0; private var totalScoreValue=0
    private var refineLvValue=0; private var serialTimesValue=0; private var elementSnValue=0
    private var elementLvValue=0; private var serialElementTimesValue=0
    private var rockSnValue: MutableList<Int>?=null
    private var randomAttrValue: MutableList<DIntKeyIntValue>?=null
    var hasQuality=false
        private set
    var hasEquipScore=false
        private set
    var hasTotalScore=false
        private set
    var hasRefineLv=false
        private set
    var hasSerialTimes=false
        private set
    var hasElementSn=false
        private set
    var hasElementLv=false
        private set
    var hasSerialElementTimes=false
        private set

    var Quality: Int
        get() = qualityValue
        set(v) { qualityValue=v;hasQuality=true }
    var EquipScore: Int
        get() = equipScoreValue
        set(v) { equipScoreValue=v;hasEquipScore=true }
    var TotalScore: Int
        get() = totalScoreValue
        set(v) { totalScoreValue=v;hasTotalScore=true }
    var RefineLv: Int
        get() = refineLvValue
        set(v) { refineLvValue=v;hasRefineLv=true }
    var SerialTimes: Int
        get() = serialTimesValue
        set(v) { serialTimesValue=v;hasSerialTimes=true }
    var ElementSn: Int
        get() = elementSnValue
        set(v) { elementSnValue=v;hasElementSn=true }
    var ElementLv: Int
        get() = elementLvValue
        set(v) { elementLvValue=v;hasElementLv=true }
    var SerialElementTimes: Int
        get() = serialElementTimesValue
        set(v) { serialElementTimesValue=v;hasSerialElementTimes=true }
    var RockSnListList: MutableList<Int>?
        get() = rockSnValue
        set(v) { rockSnValue=v }
    var RandomAttrList: MutableList<DIntKeyIntValue>?
        get() = randomAttrValue
        set(v) { randomAttrValue=v }

    val isInitialized:Boolean get()=true
    val serializedSize:Int get()=encodedSize()
    private fun encodedSize():Int {
        val w=ProtoWireRuntime.Writer()
        if(hasQuality)w.int32(1,qualityValue); if(hasEquipScore)w.int32(2,equipScoreValue)
        if(hasTotalScore)w.int32(3,totalScoreValue); if(hasRefineLv)w.int32(4,refineLvValue)
        if(hasSerialTimes)w.int32(5,serialTimesValue); rockSnValue?.forEach{w.int32(6,it)}
        if(hasElementSn)w.int32(7,elementSnValue); if(hasElementLv)w.int32(8,elementLvValue)
        randomAttrValue?.forEach{w.messageHeader(9,it.serializedSize);w.raw(it.toByteArray())}
        if(hasSerialElementTimes)w.int32(10,serialElementTimesValue)
        return w.position
    }
    fun toByteArray():ByteArray {
        val w=ProtoWireRuntime.Writer()
        if(hasQuality)w.int32(1,qualityValue); if(hasEquipScore)w.int32(2,equipScoreValue)
        if(hasTotalScore)w.int32(3,totalScoreValue); if(hasRefineLv)w.int32(4,refineLvValue)
        if(hasSerialTimes)w.int32(5,serialTimesValue); rockSnValue?.forEach{w.int32(6,it)}
        if(hasElementSn)w.int32(7,elementSnValue); if(hasElementLv)w.int32(8,elementLvValue)
        randomAttrValue?.forEach{w.messageHeader(9,it.serializedSize);w.raw(it.toByteArray())}
        if(hasSerialElementTimes)w.int32(10,serialElementTimesValue)
        return w.toByteArray()
    }
    internal fun mergeFrom(reader:ProtoWireRuntime.Reader) {
        while(true) when(val tag=reader.readTag()?:return) {
            8L->{qualityValue=reader.readInt32();hasQuality=true}
            16L->{equipScoreValue=reader.readInt32();hasEquipScore=true}
            24L->{totalScoreValue=reader.readInt32();hasTotalScore=true}
            32L->{refineLvValue=reader.readInt32();hasRefineLv=true}
            40L->{serialTimesValue=reader.readInt32();hasSerialTimes=true}
            48L,50L->{rockSnValue=reader.readInt32Array(tag).toMutableList()}
            56L->{elementSnValue=reader.readInt32();hasElementSn=true}
            64L->{elementLvValue=reader.readInt32();hasElementLv=true}
            74L->{
                if(randomAttrValue==null)randomAttrValue=mutableListOf()
                val old=reader.pushLimit(reader.readRawVarint32().toInt())
                val item=DIntKeyIntValue();item.mergeFrom(reader);reader.popLimit(old)
                randomAttrValue!!.add(item)
            }
            80L->{serialElementTimesValue=reader.readInt32();hasSerialElementTimes=true}
            else->{/* Source switch has no default: consume only the tag. */}
        }
    }
    fun clearSerializedSize(){randomAttrValue?.forEach{it.clearSerializedSize()}}
    fun reset(){
        hasQuality=false;hasEquipScore=false;hasTotalScore=false;hasRefineLv=false;hasSerialTimes=false
        rockSnValue=null;hasElementSn=false;hasElementLv=false;randomAttrValue=null;hasSerialElementTimes=false
    }
    companion object {
        fun parseFrom(bytes:ByteArray)=DEquipInfo().also{it.mergeFrom(ProtoWireRuntime.Reader(bytes))}
    }
}
