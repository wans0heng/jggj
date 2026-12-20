package net.zxgl.testserver

/** Port of ZxProtocol/Messages/DCharacter.cs. */
class DCharacter {
    private var idValue=0L; private var nameValue=""; private var characterSnValue=0
    private var professionValue=0; private var levelValue=0; private var surviveTimeValue=0L
    private var diyValue:DCharacterDiy?=null; private var combatPointValue=0L
    private var equipsValue:MutableList<Int>?=null
    private var exteriorsValue:MutableList<DExterior>?=null
    private var exteriorPrioritysValue:MutableList<DExteriorPrioriry>?=null
    private var dressSelectValue:DDressSelect?=null
    private var lastLoginTimeValue=0L; private var deleteOverTimeValue=0L
    private var wearShowPriorityValue:DWearShowPriority?=null
    private var weaponRefineLvValue=0; private var backSkinSnValue=0; private var aureoleSnValue=0
    private var magicTitleSnValue=0; private var aureoleWeaponSnValue=0; private var faceIdValue=0
    private var hairIdValue=0; private var equipInfosValue:MutableList<DEquipInfo>?=null
    private var fashionVisibleValue=false

    var hasId=false
        private set
    var hasName=false
        private set
    var hasCharacterSn=false
        private set
    var hasProfession=false
        private set
    var hasLevel=false
        private set
    var hasSurviveTime=false
        private set
    var hasDiy=false
        private set
    var hasCombatPoint=false
        private set
    var hasDressSelect=false
        private set
    var hasLastLoginTime=false
        private set
    var hasDeleteOverTime=false
        private set
    var hasWearShowPriority=false
        private set
    var hasWeaponRefineLv=false
        private set
    var hasBackSkinSn=false
        private set
    var hasAureoleSn=false
        private set
    var hasMagicTitleSn=false
        private set
    var hasAureoleWeaponSn=false
        private set
    var hasFaceId=false
        private set
    var hasHairId=false
        private set
    var hasFashionVisible=false
        private set

    var Id: Long
        get() = idValue
        set(v) { idValue=v;hasId=true }
    var Name: String
        get() = nameValue
        set(v) { nameValue=v;hasName=true }
    var CharacterSn: Int
        get() = characterSnValue
        set(v) { characterSnValue=v;hasCharacterSn=true }
    var Profession: Int
        get() = professionValue
        set(v) { professionValue=v;hasProfession=true }
    var Level: Int
        get() = levelValue
        set(v) { levelValue=v;hasLevel=true }
    var SurviveTime: Long
        get() = surviveTimeValue
        set(v) { surviveTimeValue=v;hasSurviveTime=true }
    var Diy: DCharacterDiy?
        get() = diyValue
        set(v) { diyValue=v;hasDiy=true }
    var CombatPoint: Long
        get() = combatPointValue
        set(v) { combatPointValue=v;hasCombatPoint=true }
    var EquipsList: MutableList<Int>?
        get() = equipsValue
        set(v) { equipsValue=v }
    var ExteriorsList: MutableList<DExterior>?
        get() = exteriorsValue
        set(v) { exteriorsValue=v }
    var ExteriorPrioritysList: MutableList<DExteriorPrioriry>?
        get() = exteriorPrioritysValue
        set(v) { exteriorPrioritysValue=v }
    var DressSelect: DDressSelect?
        get() = dressSelectValue
        set(v) { dressSelectValue=v;hasDressSelect=true }
    var LastLoginTime: Long
        get() = lastLoginTimeValue
        set(v) { lastLoginTimeValue=v;hasLastLoginTime=true }
    var DeleteOverTime: Long
        get() = deleteOverTimeValue
        set(v) { deleteOverTimeValue=v;hasDeleteOverTime=true }
    var WearShowPriority: DWearShowPriority?
        get() = wearShowPriorityValue
        set(v) { wearShowPriorityValue=v;hasWearShowPriority=true }
    var WeaponRefineLv: Int
        get() = weaponRefineLvValue
        set(v) { weaponRefineLvValue=v;hasWeaponRefineLv=true }
    var BackSkinSn: Int
        get() = backSkinSnValue
        set(v) { backSkinSnValue=v;hasBackSkinSn=true }
    var AureoleSn: Int
        get() = aureoleSnValue
        set(v) { aureoleSnValue=v;hasAureoleSn=true }
    var MagicTitleSn: Int
        get() = magicTitleSnValue
        set(v) { magicTitleSnValue=v;hasMagicTitleSn=true }
    var AureoleWeaponSn: Int
        get() = aureoleWeaponSnValue
        set(v) { aureoleWeaponSnValue=v;hasAureoleWeaponSn=true }
    var FaceId: Int
        get() = faceIdValue
        set(v) { faceIdValue=v;hasFaceId=true }
    var HairId: Int
        get() = hairIdValue
        set(v) { hairIdValue=v;hasHairId=true }
    var EquipInfosList: MutableList<DEquipInfo>?
        get() = equipInfosValue
        set(v) { equipInfosValue=v }
    var FashionVisible: Boolean
        get() = fashionVisibleValue
        set(v) { fashionVisibleValue=v;hasFashionVisible=true }

    val isInitialized:Boolean get()=true
    val serializedSize:Int get()=encodedSize()

    private fun writeTo(w:ProtoWireRuntime.Writer) {
        if(hasId)w.int64(1,idValue)
        if(hasName)w.string(2,nameValue)
        if(hasCharacterSn)w.int32(3,characterSnValue)
        if(hasProfession)w.int32(4,professionValue)
        if(hasLevel)w.int32(5,levelValue)
        if(hasSurviveTime)w.int64(6,surviveTimeValue)
        if(hasDiy){val b=diyValue!!.toByteArray();w.messageHeader(7,b.size);w.raw(b)}
        if(hasCombatPoint)w.int64(8,combatPointValue)
        equipsValue?.forEach{w.int32(9,it)}
        exteriorsValue?.forEach{val b=it.toByteArray();w.messageHeader(10,b.size);w.raw(b)}
        exteriorPrioritysValue?.forEach{val b=it.toByteArray();w.messageHeader(11,b.size);w.raw(b)}
        if(hasDressSelect){val b=dressSelectValue!!.toByteArray();w.messageHeader(12,b.size);w.raw(b)}
        if(hasLastLoginTime)w.int64(14,lastLoginTimeValue)
        if(hasDeleteOverTime)w.int64(15,deleteOverTimeValue)
        if(hasWearShowPriority){val b=wearShowPriorityValue!!.toByteArray();w.messageHeader(19,b.size);w.raw(b)}
        if(hasWeaponRefineLv)w.int32(20,weaponRefineLvValue)
        if(hasBackSkinSn)w.int32(21,backSkinSnValue)
        if(hasAureoleSn)w.int32(22,aureoleSnValue)
        if(hasMagicTitleSn)w.int32(23,magicTitleSnValue)
        if(hasAureoleWeaponSn)w.int32(24,aureoleWeaponSnValue)
        if(hasFaceId)w.int32(25,faceIdValue)
        if(hasHairId)w.int32(26,hairIdValue)
        equipInfosValue?.forEach{val b=it.toByteArray();w.messageHeader(27,b.size);w.raw(b)}
        if(hasFashionVisible)w.bool(28,fashionVisibleValue)
    }
    private fun encodedSize():Int=ProtoWireRuntime.Writer().also{writeTo(it)}.position
    fun toByteArray():ByteArray=ProtoWireRuntime.Writer().also{writeTo(it)}.toByteArray()

    internal fun mergeFrom(reader:ProtoWireRuntime.Reader) {
        while(true) when(val tag=reader.readTag()?:return) {
            8L->{idValue=reader.readInt64();hasId=true}
            18L->{nameValue=reader.readString();hasName=true}
            24L->{characterSnValue=reader.readInt32();hasCharacterSn=true}
            32L->{professionValue=reader.readInt32();hasProfession=true}
            40L->{levelValue=reader.readInt32();hasLevel=true}
            48L->{surviveTimeValue=reader.readInt64();hasSurviveTime=true}
            58L->{hasDiy=true;val old=reader.pushLimit(reader.readRawVarint32().toInt());val m=DCharacterDiy();m.mergeFrom(reader);reader.popLimit(old);diyValue=m}
            64L->{combatPointValue=reader.readInt64();hasCombatPoint=true}
            72L,74L->{equipsValue=reader.readInt32Array(tag).toMutableList()}
            82L->{if(exteriorsValue==null)exteriorsValue=mutableListOf();val old=reader.pushLimit(reader.readRawVarint32().toInt());val m=DExterior();m.mergeFrom(reader);reader.popLimit(old);exteriorsValue!!.add(m)}
            90L->{if(exteriorPrioritysValue==null)exteriorPrioritysValue=mutableListOf();val old=reader.pushLimit(reader.readRawVarint32().toInt());val m=DExteriorPrioriry();m.mergeFrom(reader);reader.popLimit(old);exteriorPrioritysValue!!.add(m)}
            98L->{hasDressSelect=true;val old=reader.pushLimit(reader.readRawVarint32().toInt());val m=DDressSelect();m.mergeFrom(reader);reader.popLimit(old);dressSelectValue=m}
            112L->{lastLoginTimeValue=reader.readInt64();hasLastLoginTime=true}
            120L->{deleteOverTimeValue=reader.readInt64();hasDeleteOverTime=true}
            154L->{hasWearShowPriority=true;val old=reader.pushLimit(reader.readRawVarint32().toInt());val m=DWearShowPriority();m.mergeFrom(reader);reader.popLimit(old);wearShowPriorityValue=m}
            160L->{weaponRefineLvValue=reader.readInt32();hasWeaponRefineLv=true}
            168L->{backSkinSnValue=reader.readInt32();hasBackSkinSn=true}
            176L->{aureoleSnValue=reader.readInt32();hasAureoleSn=true}
            184L->{magicTitleSnValue=reader.readInt32();hasMagicTitleSn=true}
            192L->{aureoleWeaponSnValue=reader.readInt32();hasAureoleWeaponSn=true}
            200L->{faceIdValue=reader.readInt32();hasFaceId=true}
            208L->{hairIdValue=reader.readInt32();hasHairId=true}
            218L->{if(equipInfosValue==null)equipInfosValue=mutableListOf();val old=reader.pushLimit(reader.readRawVarint32().toInt());val m=DEquipInfo();m.mergeFrom(reader);reader.popLimit(old);equipInfosValue!!.add(m)}
            224L->{fashionVisibleValue=reader.readBool();hasFashionVisible=true}
            else->{/* Source switch has no default: consume only the tag. */}
        }
    }
    fun clearSerializedSize(){
        diyValue?.clearSerializedSize()
        exteriorsValue?.forEach{it.clearSerializedSize()}
        exteriorPrioritysValue?.forEach{it.clearSerializedSize()}
        dressSelectValue?.clearSerializedSize()
        wearShowPriorityValue?.clearSerializedSize()
        equipInfosValue?.forEach{it.clearSerializedSize()}
    }
    fun reset(){
        hasId=false;hasName=false;hasCharacterSn=false;hasProfession=false;hasLevel=false;hasSurviveTime=false
        hasDiy=false;hasCombatPoint=false;equipsValue=null;exteriorsValue=null;exteriorPrioritysValue=null
        hasDressSelect=false;hasLastLoginTime=false;hasDeleteOverTime=false;hasWearShowPriority=false
        hasWeaponRefineLv=false;hasBackSkinSn=false;hasAureoleSn=false;hasMagicTitleSn=false
        hasAureoleWeaponSn=false;hasFaceId=false;hasHairId=false;equipInfosValue=null;hasFashionVisible=false
    }
    companion object {
        fun parseFrom(bytes:ByteArray)=DCharacter().also{it.mergeFrom(ProtoWireRuntime.Reader(bytes))}
    }
}
