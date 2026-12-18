# AssetMod exact TypeInfo xref method ownership

Target GOT slot: 0x03250DD8; relocation addend: 0x0333DC68 (AssetMod TypeInfo).

## Xref 0x10CAE04
- Nearest preceding dump.cs method: private void createModules() { } (RVA 0x10CADD8)
- Next method RVA: 0x10CB3F4 private void OnILAssemblyLoadFinish() { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10cadbc:	aa1f03e2 	mov	x2, xzr
 10cadc0:	f84307f5 	ldr	x21, [sp], #48
 10cadc4:	17f8f5b7 	b	f084a0 <__start_il2cpp@@Base+0x345878>
 10cadc8:	97ea547c 	bl	b5ffb8 <WriteZStream@@Base+0xa384>
 10cadcc:	97ea5486 	bl	b5ffe4 <WriteZStream@@Base+0xa3b0>
 10cadd0:	aa1f03e1 	mov	x1, xzr
 10cadd4:	97ea546a 	bl	b5ff7c <WriteZStream@@Base+0xa348>
 10cadd8:	a9bd57f6 	stp	x22, x21, [sp, #-48]!
 10caddc:	a9014ff4 	stp	x20, x19, [sp, #16]
 10cade0:	a9027bfd 	stp	x29, x30, [sp, #32]
 10cade4:	910083fd 	add	x29, sp, #0x20
 10cade8:	d0011ef4 	adrp	x20, 34a8000 <__bss_start__@@Base+0x1f70>
 10cadec:	3971b288 	ldrb	w8, [x20, #3180]
 10cadf0:	aa0003f3 	mov	x19, x0
 10cadf4:	370004e8 	tbnz	w8, #0, 10cae90 <__start_il2cpp@@Base+0x508268>
 10cadf8:	f0010c60 	adrp	x0, 3259000 <_ZTISt10bad_typeid@@Base+0x141c0>
 10cadfc:	f943bc00 	ldr	x0, [x0, #1912]
 10cae00:	97ea5437 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae04:	d0010c20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10cae08:	f946ec00 	ldr	x0, [x0, #3544]
 10cae0c:	97ea5434 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae10:	f0010e40 	adrp	x0, 3295000 <_ZTISt10bad_typeid@@Base+0x501c0>
 10cae14:	f945b400 	ldr	x0, [x0, #2920]
 10cae18:	97ea5431 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae1c:	f0010be0 	adrp	x0, 3249000 <_ZTISt10bad_typeid@@Base+0x41c0>
 10cae20:	f946f400 	ldr	x0, [x0, #3560]
 10cae24:	97ea542e 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae28:	f0010dc0 	adrp	x0, 3285000 <_ZTISt10bad_typeid@@Base+0x401c0>
 10cae2c:	f9416c00 	ldr	x0, [x0, #728]
 10cae30:	97ea542b 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae34:	d0010d60 	adrp	x0, 3278000 <_ZTISt10bad_typeid@@Base+0x331c0>
 10cae38:	f9409000 	ldr	x0, [x0, #288]
 10cae3c:	97ea5428 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae40:	b0010e80 	adrp	x0, 329b000 <_ZTISt10bad_typeid@@Base+0x561c0>
 10cae44:	f945ec00 	ldr	x0, [x0, #3032]
 10cae48:	97ea5425 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae4c:	d0010d20 	adrp	x0, 3270000 <_ZTISt10bad_typeid@@Base+0x2b1c0>
 10cae50:	f9423400 	ldr	x0, [x0, #1128]
 10cae54:	97ea5422 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae58:	d0010c00 	adrp	x0, 324c000 <_ZTISt10bad_typeid@@Base+0x71c0>
 10cae5c:	f9439c00 	ldr	x0, [x0, #1848]
 10cae60:	97ea541f 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae64:	90010e40 	adrp	x0, 3292000 <_ZTISt10bad_typeid@@Base+0x4d1c0>
 10cae68:	f9427c00 	ldr	x0, [x0, #1272]
 10cae6c:	97ea541c 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cae70:	d0010ec0 	adrp	x0, 32a4000 <_ZTISt10bad_typeid@@Base+0x5f1c0>

## Xref 0x10CB2F4
- Nearest preceding dump.cs method: private void createModules() { } (RVA 0x10CADD8)
- Next method RVA: 0x10CB3F4 private void OnILAssemblyLoadFinish() { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10cb2ac:	d0010e40 	adrp	x0, 3295000 <_ZTISt10bad_typeid@@Base+0x501c0>
 10cb2b0:	f945b400 	ldr	x0, [x0, #2920]
 10cb2b4:	97ea530a 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cb2b8:	320003e8 	orr	w8, wzr, #0x1
 10cb2bc:	392cd6c8 	strb	w8, [x22, #2869]
 10cb2c0:	f94002a0 	ldr	x0, [x21]
 10cb2c4:	3944cc08 	ldrb	w8, [x0, #307]
 10cb2c8:	361000a8 	tbz	w8, #2, 10cb2dc <__start_il2cpp@@Base+0x5086b4>
 10cb2cc:	b940e008 	ldr	w8, [x0, #224]
 10cb2d0:	35000068 	cbnz	w8, 10cb2dc <__start_il2cpp@@Base+0x5086b4>
 10cb2d4:	97ea532e 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10cb2d8:	f94002a0 	ldr	x0, [x21]
 10cb2dc:	b40008b4 	cbz	x20, 10cb3f0 <__start_il2cpp@@Base+0x5087c8>
 10cb2e0:	f9405c08 	ldr	x8, [x0, #184]
 10cb2e4:	aa1403e0 	mov	x0, x20
 10cb2e8:	aa1f03e2 	mov	x2, xzr
 10cb2ec:	f9400101 	ldr	x1, [x8]
 10cb2f0:	9407c57e 	bl	12bc8e8 <__start_il2cpp@@Base+0x6f9cc0>
 10cb2f4:	b0010c35 	adrp	x21, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10cb2f8:	f946eeb5 	ldr	x21, [x21, #3544]
 10cb2fc:	f9400e74 	ldr	x20, [x19, #24]
 10cb300:	f94002a0 	ldr	x0, [x21]
 10cb304:	3944cc08 	ldrb	w8, [x0, #307]
 10cb308:	36100088 	tbz	w8, #2, 10cb318 <__start_il2cpp@@Base+0x5086f0>
 10cb30c:	b940e008 	ldr	w8, [x0, #224]
 10cb310:	35000048 	cbnz	w8, 10cb318 <__start_il2cpp@@Base+0x5086f0>
 10cb314:	97ea531e 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10cb318:	b0011ef6 	adrp	x22, 34a8000 <__bss_start__@@Base+0x1f70>
 10cb31c:	39739ec8 	ldrb	w8, [x22, #3303]
 10cb320:	350000c8 	cbnz	w8, 10cb338 <__start_il2cpp@@Base+0x508710>
 10cb324:	b0010c20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10cb328:	f946ec00 	ldr	x0, [x0, #3544]
 10cb32c:	97ea52ec 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cb330:	320003e8 	orr	w8, wzr, #0x1
 10cb334:	39339ec8 	strb	w8, [x22, #3303]
 10cb338:	f94002a0 	ldr	x0, [x21]
 10cb33c:	3944cc08 	ldrb	w8, [x0, #307]
 10cb340:	361000a8 	tbz	w8, #2, 10cb354 <__start_il2cpp@@Base+0x50872c>
 10cb344:	b940e008 	ldr	w8, [x0, #224]
 10cb348:	35000068 	cbnz	w8, 10cb354 <__start_il2cpp@@Base+0x50872c>
 10cb34c:	97ea5310 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10cb350:	f94002a0 	ldr	x0, [x21]
 10cb354:	b40004f4 	cbz	x20, 10cb3f0 <__start_il2cpp@@Base+0x5087c8>
 10cb358:	f9405c08 	ldr	x8, [x0, #184]
 10cb35c:	aa1403e0 	mov	x0, x20
 10cb360:	aa1f03e2 	mov	x2, xzr

## Xref 0x10CB324
- Nearest preceding dump.cs method: private void createModules() { } (RVA 0x10CADD8)
- Next method RVA: 0x10CB3F4 private void OnILAssemblyLoadFinish() { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10cb2dc:	b40008b4 	cbz	x20, 10cb3f0 <__start_il2cpp@@Base+0x5087c8>
 10cb2e0:	f9405c08 	ldr	x8, [x0, #184]
 10cb2e4:	aa1403e0 	mov	x0, x20
 10cb2e8:	aa1f03e2 	mov	x2, xzr
 10cb2ec:	f9400101 	ldr	x1, [x8]
 10cb2f0:	9407c57e 	bl	12bc8e8 <__start_il2cpp@@Base+0x6f9cc0>
 10cb2f4:	b0010c35 	adrp	x21, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10cb2f8:	f946eeb5 	ldr	x21, [x21, #3544]
 10cb2fc:	f9400e74 	ldr	x20, [x19, #24]
 10cb300:	f94002a0 	ldr	x0, [x21]
 10cb304:	3944cc08 	ldrb	w8, [x0, #307]
 10cb308:	36100088 	tbz	w8, #2, 10cb318 <__start_il2cpp@@Base+0x5086f0>
 10cb30c:	b940e008 	ldr	w8, [x0, #224]
 10cb310:	35000048 	cbnz	w8, 10cb318 <__start_il2cpp@@Base+0x5086f0>
 10cb314:	97ea531e 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10cb318:	b0011ef6 	adrp	x22, 34a8000 <__bss_start__@@Base+0x1f70>
 10cb31c:	39739ec8 	ldrb	w8, [x22, #3303]
 10cb320:	350000c8 	cbnz	w8, 10cb338 <__start_il2cpp@@Base+0x508710>
 10cb324:	b0010c20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10cb328:	f946ec00 	ldr	x0, [x0, #3544]
 10cb32c:	97ea52ec 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10cb330:	320003e8 	orr	w8, wzr, #0x1
 10cb334:	39339ec8 	strb	w8, [x22, #3303]
 10cb338:	f94002a0 	ldr	x0, [x21]
 10cb33c:	3944cc08 	ldrb	w8, [x0, #307]
 10cb340:	361000a8 	tbz	w8, #2, 10cb354 <__start_il2cpp@@Base+0x50872c>
 10cb344:	b940e008 	ldr	w8, [x0, #224]
 10cb348:	35000068 	cbnz	w8, 10cb354 <__start_il2cpp@@Base+0x50872c>
 10cb34c:	97ea5310 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10cb350:	f94002a0 	ldr	x0, [x21]
 10cb354:	b40004f4 	cbz	x20, 10cb3f0 <__start_il2cpp@@Base+0x5087c8>
 10cb358:	f9405c08 	ldr	x8, [x0, #184]
 10cb35c:	aa1403e0 	mov	x0, x20
 10cb360:	aa1f03e2 	mov	x2, xzr
 10cb364:	f9400101 	ldr	x1, [x8]
 10cb368:	9407c560 	bl	12bc8e8 <__start_il2cpp@@Base+0x6f9cc0>
 10cb36c:	d0010bf4 	adrp	x20, 3249000 <_ZTISt10bad_typeid@@Base+0x41c0>
 10cb370:	f946f694 	ldr	x20, [x20, #3560]
 10cb374:	f9400e73 	ldr	x19, [x19, #24]
 10cb378:	f9400280 	ldr	x0, [x20]
 10cb37c:	3944cc08 	ldrb	w8, [x0, #307]
 10cb380:	36100088 	tbz	w8, #2, 10cb390 <__start_il2cpp@@Base+0x508768>
 10cb384:	b940e008 	ldr	w8, [x0, #224]
 10cb388:	35000048 	cbnz	w8, 10cb390 <__start_il2cpp@@Base+0x508768>
 10cb38c:	97ea5300 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10cb390:	90011ef5 	adrp	x21, 34a7000 <__bss_start__@@Base+0xf70>

## Xref 0x10EBD24
- Nearest preceding dump.cs method: public static AssetMod get_Inst() { } (RVA 0x10EBD0C)
- Next method RVA: 0x10EBD70 public void AddPreload(string assetName, Action callback, bool isUI = False) { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10ebcdc:	97e9d0b3 	bl	b5ffa8 <WriteZStream@@Base+0xa374>
 10ebce0:	f0010c68 	adrp	x8, 327a000 <_ZTISt10bad_typeid@@Base+0x351c0>
 10ebce4:	f9434908 	ldr	x8, [x8, #1680]
 10ebce8:	aa0003f4 	mov	x20, x0
 10ebcec:	f9400101 	ldr	x1, [x8]
 10ebcf0:	9443051b 	bl	21ad15c <__start_il2cpp@@Base+0x15ea534>
 10ebcf4:	f9000e74 	str	x20, [x19, #24]
 10ebcf8:	a9417bfd 	ldp	x29, x30, [sp, #16]
 10ebcfc:	aa1303e0 	mov	x0, x19
 10ebd00:	aa1f03e1 	mov	x1, xzr
 10ebd04:	a8c24ff4 	ldp	x20, x19, [sp], #32
 10ebd08:	17f967e3 	b	f45c94 <__start_il2cpp@@Base+0x38306c>
 10ebd0c:	f81e0ff3 	str	x19, [sp, #-32]!
 10ebd10:	a9017bfd 	stp	x29, x30, [sp, #16]
 10ebd14:	910043fd 	add	x29, sp, #0x10
 10ebd18:	b0011df3 	adrp	x19, 34a8000 <__bss_start__@@Base+0x1f70>
 10ebd1c:	3975f668 	ldrb	w8, [x19, #3453]
 10ebd20:	370000c8 	tbnz	w8, #0, 10ebd38 <__start_il2cpp@@Base+0x529110>
 10ebd24:	b0010b20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ebd28:	f946ec00 	ldr	x0, [x0, #3544]
 10ebd2c:	97e9d06c 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10ebd30:	320003e8 	orr	w8, wzr, #0x1
 10ebd34:	3935f668 	strb	w8, [x19, #3453]
 10ebd38:	b0010b33 	adrp	x19, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ebd3c:	f946ee73 	ldr	x19, [x19, #3544]
 10ebd40:	f9400260 	ldr	x0, [x19]
 10ebd44:	3944cc08 	ldrb	w8, [x0, #307]
 10ebd48:	361000a8 	tbz	w8, #2, 10ebd5c <__start_il2cpp@@Base+0x529134>
 10ebd4c:	b940e008 	ldr	w8, [x0, #224]
 10ebd50:	35000068 	cbnz	w8, 10ebd5c <__start_il2cpp@@Base+0x529134>
 10ebd54:	97e9d08e 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10ebd58:	f9400260 	ldr	x0, [x19]
 10ebd5c:	f9405c08 	ldr	x8, [x0, #184]
 10ebd60:	a9417bfd 	ldp	x29, x30, [sp, #16]
 10ebd64:	f9400100 	ldr	x0, [x8]
 10ebd68:	f84207f3 	ldr	x19, [sp], #32
 10ebd6c:	d65f03c0 	ret
 10ebd70:	f81c0ff7 	str	x23, [sp, #-64]!
 10ebd74:	a90157f6 	stp	x22, x21, [sp, #16]
 10ebd78:	a9024ff4 	stp	x20, x19, [sp, #32]
 10ebd7c:	a9037bfd 	stp	x29, x30, [sp, #48]
 10ebd80:	9100c3fd 	add	x29, sp, #0x30
 10ebd84:	b0011df7 	adrp	x23, 34a8000 <__bss_start__@@Base+0x1f70>
 10ebd88:	3975fae8 	ldrb	w8, [x23, #3454]
 10ebd8c:	2a0303f6 	mov	w22, w3
 10ebd90:	aa0203f4 	mov	x20, x2

## Xref 0x10EBD38
- Nearest preceding dump.cs method: public static AssetMod get_Inst() { } (RVA 0x10EBD0C)
- Next method RVA: 0x10EBD70 public void AddPreload(string assetName, Action callback, bool isUI = False) { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10ebcf0:	9443051b 	bl	21ad15c <__start_il2cpp@@Base+0x15ea534>
 10ebcf4:	f9000e74 	str	x20, [x19, #24]
 10ebcf8:	a9417bfd 	ldp	x29, x30, [sp, #16]
 10ebcfc:	aa1303e0 	mov	x0, x19
 10ebd00:	aa1f03e1 	mov	x1, xzr
 10ebd04:	a8c24ff4 	ldp	x20, x19, [sp], #32
 10ebd08:	17f967e3 	b	f45c94 <__start_il2cpp@@Base+0x38306c>
 10ebd0c:	f81e0ff3 	str	x19, [sp, #-32]!
 10ebd10:	a9017bfd 	stp	x29, x30, [sp, #16]
 10ebd14:	910043fd 	add	x29, sp, #0x10
 10ebd18:	b0011df3 	adrp	x19, 34a8000 <__bss_start__@@Base+0x1f70>
 10ebd1c:	3975f668 	ldrb	w8, [x19, #3453]
 10ebd20:	370000c8 	tbnz	w8, #0, 10ebd38 <__start_il2cpp@@Base+0x529110>
 10ebd24:	b0010b20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ebd28:	f946ec00 	ldr	x0, [x0, #3544]
 10ebd2c:	97e9d06c 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10ebd30:	320003e8 	orr	w8, wzr, #0x1
 10ebd34:	3935f668 	strb	w8, [x19, #3453]
 10ebd38:	b0010b33 	adrp	x19, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ebd3c:	f946ee73 	ldr	x19, [x19, #3544]
 10ebd40:	f9400260 	ldr	x0, [x19]
 10ebd44:	3944cc08 	ldrb	w8, [x0, #307]
 10ebd48:	361000a8 	tbz	w8, #2, 10ebd5c <__start_il2cpp@@Base+0x529134>
 10ebd4c:	b940e008 	ldr	w8, [x0, #224]
 10ebd50:	35000068 	cbnz	w8, 10ebd5c <__start_il2cpp@@Base+0x529134>
 10ebd54:	97e9d08e 	bl	b5ff8c <WriteZStream@@Base+0xa358>
 10ebd58:	f9400260 	ldr	x0, [x19]
 10ebd5c:	f9405c08 	ldr	x8, [x0, #184]
 10ebd60:	a9417bfd 	ldp	x29, x30, [sp, #16]
 10ebd64:	f9400100 	ldr	x0, [x8]
 10ebd68:	f84207f3 	ldr	x19, [sp], #32
 10ebd6c:	d65f03c0 	ret
 10ebd70:	f81c0ff7 	str	x23, [sp, #-64]!
 10ebd74:	a90157f6 	stp	x22, x21, [sp, #16]
 10ebd78:	a9024ff4 	stp	x20, x19, [sp, #32]
 10ebd7c:	a9037bfd 	stp	x29, x30, [sp, #48]
 10ebd80:	9100c3fd 	add	x29, sp, #0x30
 10ebd84:	b0011df7 	adrp	x23, 34a8000 <__bss_start__@@Base+0x1f70>
 10ebd88:	3975fae8 	ldrb	w8, [x23, #3454]
 10ebd8c:	2a0303f6 	mov	w22, w3
 10ebd90:	aa0203f4 	mov	x20, x2
 10ebd94:	aa0103f3 	mov	x19, x1
 10ebd98:	aa0003f5 	mov	x21, x0
 10ebd9c:	370001e8 	tbnz	w8, #0, 10ebdd8 <__start_il2cpp@@Base+0x5291b0>
 10ebda0:	b0010c00 	adrp	x0, 326c000 <_ZTISt10bad_typeid@@Base+0x271c0>
 10ebda4:	f947bc00 	ldr	x0, [x0, #3960]

## Xref 0x10EC160
- Nearest preceding dump.cs method: private static void .cctor() { } (RVA 0x10EC148)
- Next method RVA: 0x10EC1A4 protected void Clear(IList source) { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10ec118:	b9401a88 	ldr	w8, [x20, #24]
 10ec11c:	910006b5 	add	x21, x21, #0x1
 10ec120:	eb28c2bf 	cmp	x21, w8, sxtw
 10ec124:	54fffe6b 	b.lt	10ec0f0 <__start_il2cpp@@Base+0x5294c8>  // b.tstop
 10ec128:	a9427bfd 	ldp	x29, x30, [sp, #32]
 10ec12c:	a9414ff4 	ldp	x20, x19, [sp, #16]
 10ec130:	a8c357f6 	ldp	x22, x21, [sp], #48
 10ec134:	d65f03c0 	ret
 10ec138:	97e9cfab 	bl	b5ffe4 <WriteZStream@@Base+0xa3b0>
 10ec13c:	aa1f03e1 	mov	x1, xzr
 10ec140:	97e9cf8f 	bl	b5ff7c <WriteZStream@@Base+0xa348>
 10ec144:	97e9cf9d 	bl	b5ffb8 <WriteZStream@@Base+0xa384>
 10ec148:	a9be4ff4 	stp	x20, x19, [sp, #-32]!
 10ec14c:	a9017bfd 	stp	x29, x30, [sp, #16]
 10ec150:	910043fd 	add	x29, sp, #0x10
 10ec154:	90011df3 	adrp	x19, 34a8000 <__bss_start__@@Base+0x1f70>
 10ec158:	39760268 	ldrb	w8, [x19, #3456]
 10ec15c:	370000c8 	tbnz	w8, #0, 10ec174 <__start_il2cpp@@Base+0x52954c>
 10ec160:	90010b20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ec164:	f946ec00 	ldr	x0, [x0, #3544]
 10ec168:	97e9cf5d 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10ec16c:	320003e8 	orr	w8, wzr, #0x1
 10ec170:	39360268 	strb	w8, [x19, #3456]
 10ec174:	90010b34 	adrp	x20, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ec178:	f946ee94 	ldr	x20, [x20, #3544]
 10ec17c:	f9400280 	ldr	x0, [x20]
 10ec180:	97e9cf8a 	bl	b5ffa8 <WriteZStream@@Base+0xa374>
 10ec184:	aa0003f3 	mov	x19, x0
 10ec188:	97fffec3 	bl	10ebc94 <__start_il2cpp@@Base+0x52906c>
 10ec18c:	f9400288 	ldr	x8, [x20]
 10ec190:	f9405d08 	ldr	x8, [x8, #184]
 10ec194:	f9000113 	str	x19, [x8]
 10ec198:	a9417bfd 	ldp	x29, x30, [sp, #16]
 10ec19c:	a8c24ff4 	ldp	x20, x19, [sp], #32
 10ec1a0:	d65f03c0 	ret
 10ec1a4:	a9be4ff4 	stp	x20, x19, [sp, #-32]!
 10ec1a8:	a9017bfd 	stp	x29, x30, [sp, #16]
 10ec1ac:	910043fd 	add	x29, sp, #0x10
 10ec1b0:	90011df4 	adrp	x20, 34a8000 <__bss_start__@@Base+0x1f70>
 10ec1b4:	39760688 	ldrb	w8, [x20, #3457]
 10ec1b8:	aa0103f3 	mov	x19, x1
 10ec1bc:	370000c8 	tbnz	w8, #0, 10ec1d4 <__start_il2cpp@@Base+0x5295ac>
 10ec1c0:	d0010b80 	adrp	x0, 325e000 <_ZTISt10bad_typeid@@Base+0x191c0>
 10ec1c4:	f9469400 	ldr	x0, [x0, #3368]
 10ec1c8:	97e9cf45 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10ec1cc:	320003e8 	orr	w8, wzr, #0x1

## Xref 0x10EC174
- Nearest preceding dump.cs method: private static void .cctor() { } (RVA 0x10EC148)
- Next method RVA: 0x10EC1A4 protected void Clear(IList source) { }
- Nearest-preceding mapping is a candidate until native function boundaries are checked.
Disassembly context:
 10ec12c:	a9414ff4 	ldp	x20, x19, [sp, #16]
 10ec130:	a8c357f6 	ldp	x22, x21, [sp], #48
 10ec134:	d65f03c0 	ret
 10ec138:	97e9cfab 	bl	b5ffe4 <WriteZStream@@Base+0xa3b0>
 10ec13c:	aa1f03e1 	mov	x1, xzr
 10ec140:	97e9cf8f 	bl	b5ff7c <WriteZStream@@Base+0xa348>
 10ec144:	97e9cf9d 	bl	b5ffb8 <WriteZStream@@Base+0xa384>
 10ec148:	a9be4ff4 	stp	x20, x19, [sp, #-32]!
 10ec14c:	a9017bfd 	stp	x29, x30, [sp, #16]
 10ec150:	910043fd 	add	x29, sp, #0x10
 10ec154:	90011df3 	adrp	x19, 34a8000 <__bss_start__@@Base+0x1f70>
 10ec158:	39760268 	ldrb	w8, [x19, #3456]
 10ec15c:	370000c8 	tbnz	w8, #0, 10ec174 <__start_il2cpp@@Base+0x52954c>
 10ec160:	90010b20 	adrp	x0, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ec164:	f946ec00 	ldr	x0, [x0, #3544]
 10ec168:	97e9cf5d 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10ec16c:	320003e8 	orr	w8, wzr, #0x1
 10ec170:	39360268 	strb	w8, [x19, #3456]
 10ec174:	90010b34 	adrp	x20, 3250000 <_ZTISt10bad_typeid@@Base+0xb1c0>
 10ec178:	f946ee94 	ldr	x20, [x20, #3544]
 10ec17c:	f9400280 	ldr	x0, [x20]
 10ec180:	97e9cf8a 	bl	b5ffa8 <WriteZStream@@Base+0xa374>
 10ec184:	aa0003f3 	mov	x19, x0
 10ec188:	97fffec3 	bl	10ebc94 <__start_il2cpp@@Base+0x52906c>
 10ec18c:	f9400288 	ldr	x8, [x20]
 10ec190:	f9405d08 	ldr	x8, [x8, #184]
 10ec194:	f9000113 	str	x19, [x8]
 10ec198:	a9417bfd 	ldp	x29, x30, [sp, #16]
 10ec19c:	a8c24ff4 	ldp	x20, x19, [sp], #32
 10ec1a0:	d65f03c0 	ret
 10ec1a4:	a9be4ff4 	stp	x20, x19, [sp, #-32]!
 10ec1a8:	a9017bfd 	stp	x29, x30, [sp, #16]
 10ec1ac:	910043fd 	add	x29, sp, #0x10
 10ec1b0:	90011df4 	adrp	x20, 34a8000 <__bss_start__@@Base+0x1f70>
 10ec1b4:	39760688 	ldrb	w8, [x20, #3457]
 10ec1b8:	aa0103f3 	mov	x19, x1
 10ec1bc:	370000c8 	tbnz	w8, #0, 10ec1d4 <__start_il2cpp@@Base+0x5295ac>
 10ec1c0:	d0010b80 	adrp	x0, 325e000 <_ZTISt10bad_typeid@@Base+0x191c0>
 10ec1c4:	f9469400 	ldr	x0, [x0, #3368]
 10ec1c8:	97e9cf45 	bl	b5fedc <WriteZStream@@Base+0xa2a8>
 10ec1cc:	320003e8 	orr	w8, wzr, #0x1
 10ec1d0:	39360688 	strb	w8, [x20, #3457]
 10ec1d4:	b40002b3 	cbz	x19, 10ec228 <__start_il2cpp@@Base+0x529600>
 10ec1d8:	d0010b8a 	adrp	x10, 325e000 <_ZTISt10bad_typeid@@Base+0x191c0>
 10ec1dc:	f9400268 	ldr	x8, [x19]
 10ec1e0:	f946954a 	ldr	x10, [x10, #3368]

