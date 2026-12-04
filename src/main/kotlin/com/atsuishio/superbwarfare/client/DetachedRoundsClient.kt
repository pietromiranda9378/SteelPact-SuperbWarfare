package com.atsuishio.superbwarfare.client

public object DetachedRoundsClient {
   @JvmStatic
   public fun accept(records: ByteArray) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: aload 0
      // 001: ldc "records"
      // 003: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 006: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 009: getfield net/minecraft/client/Minecraft.level Lnet/minecraft/client/multiplayer/ClientLevel
      // 00c: dup
      // 00d: ifnonnull 012
      // 010: pop
      // 011: return
      // 012: astore 1
      // 013: new net/minecraft/network/FriendlyByteBuf
      // 016: dup
      // 017: aload 0
      // 018: invokestatic io/netty/buffer/Unpooled.wrappedBuffer ([B)Lio/netty/buffer/ByteBuf
      // 01b: invokespecial net/minecraft/network/FriendlyByteBuf.<init> (Lio/netty/buffer/ByteBuf;)V
      // 01e: astore 2
      // 01f: aload 2
      // 020: invokevirtual net/minecraft/network/FriendlyByteBuf.isReadable ()Z
      // 023: ifeq 1a9
      // 026: getstatic net/minecraft/core/registries/BuiltInRegistries.ENTITY_TYPE Lnet/minecraft/core/DefaultedRegistry
      // 029: aload 2
      // 02a: invokevirtual net/minecraft/network/FriendlyByteBuf.readVarInt ()I
      // 02d: invokeinterface net/minecraft/core/DefaultedRegistry.byId (I)Ljava/lang/Object; 2
      // 032: dup
      // 033: ldc "byId(...)"
      // 035: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 038: checkcast net/minecraft/world/entity/EntityType
      // 03b: astore 3
      // 03c: aload 2
      // 03d: invokevirtual net/minecraft/network/FriendlyByteBuf.readVarInt ()I
      // 040: istore 4
      // 042: aload 2
      // 043: invokevirtual net/minecraft/network/FriendlyByteBuf.readUUID ()Ljava/util/UUID
      // 046: astore 5
      // 048: aload 2
      // 049: invokevirtual net/minecraft/network/FriendlyByteBuf.readDouble ()D
      // 04c: dstore 6
      // 04e: aload 2
      // 04f: invokevirtual net/minecraft/network/FriendlyByteBuf.readDouble ()D
      // 052: dstore 8
      // 054: aload 2
      // 055: invokevirtual net/minecraft/network/FriendlyByteBuf.readDouble ()D
      // 058: dstore 10
      // 05a: aload 2
      // 05b: invokevirtual net/minecraft/network/FriendlyByteBuf.readByte ()B
      // 05e: istore 12
      // 060: aload 2
      // 061: invokevirtual net/minecraft/network/FriendlyByteBuf.readByte ()B
      // 064: istore 13
      // 066: aload 2
      // 067: invokevirtual net/minecraft/network/FriendlyByteBuf.readByte ()B
      // 06a: istore 14
      // 06c: aload 2
      // 06d: invokevirtual net/minecraft/network/FriendlyByteBuf.readShort ()S
      // 070: istore 15
      // 072: aload 2
      // 073: invokevirtual net/minecraft/network/FriendlyByteBuf.readShort ()S
      // 076: istore 16
      // 078: aload 2
      // 079: invokevirtual net/minecraft/network/FriendlyByteBuf.readShort ()S
      // 07c: istore 17
      // 07e: aload 2
      // 07f: aload 2
      // 080: invokevirtual net/minecraft/network/FriendlyByteBuf.readVarInt ()I
      // 083: invokevirtual net/minecraft/network/FriendlyByteBuf.readBytes (I)Lio/netty/buffer/ByteBuf
      // 086: astore 18
      // 088: new java/util/ArrayList
      // 08b: dup
      // 08c: invokespecial java/util/ArrayList.<init> ()V
      // 08f: astore 19
      // 091: nop
      // 092: aload 2
      // 093: invokevirtual net/minecraft/network/FriendlyByteBuf.readUnsignedByte ()S
      // 096: istore 20
      // 098: iload 20
      // 09a: sipush 255
      // 09d: if_icmpeq 0b4
      // 0a0: aload 19
      // 0a2: checkcast java/util/Collection
      // 0a5: aload 2
      // 0a6: iload 20
      // 0a8: invokestatic net/minecraft/network/syncher/SynchedEntityData$DataValue.read (Lnet/minecraft/network/FriendlyByteBuf;I)Lnet/minecraft/network/syncher/SynchedEntityData$DataValue
      // 0ab: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 0b0: pop
      // 0b1: goto 091
      // 0b4: aload 3
      // 0b5: aload 1
      // 0b6: checkcast net/minecraft/world/level/Level
      // 0b9: invokevirtual net/minecraft/world/entity/EntityType.create (Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/entity/Entity
      // 0bc: astore 20
      // 0be: aload 20
      // 0c0: ifnonnull 0cc
      // 0c3: aload 18
      // 0c5: invokevirtual io/netty/buffer/ByteBuf.release ()Z
      // 0c8: pop
      // 0c9: goto 01f
      // 0cc: aload 20
      // 0ce: dload 6
      // 0d0: dload 8
      // 0d2: dload 10
      // 0d4: invokevirtual net/minecraft/world/entity/Entity.syncPacketPositionCodec (DDD)V
      // 0d7: aload 20
      // 0d9: dload 6
      // 0db: dload 8
      // 0dd: dload 10
      // 0df: iload 13
      // 0e1: sipush 360
      // 0e4: imul
      // 0e5: i2f
      // 0e6: ldc 256.0
      // 0e8: fdiv
      // 0e9: iload 12
      // 0eb: sipush 360
      // 0ee: imul
      // 0ef: i2f
      // 0f0: ldc 256.0
      // 0f2: fdiv
      // 0f3: invokevirtual net/minecraft/world/entity/Entity.absMoveTo (DDDFF)V
      // 0f6: aload 20
      // 0f8: iload 14
      // 0fa: sipush 360
      // 0fd: imul
      // 0fe: i2f
      // 0ff: ldc 256.0
      // 101: fdiv
      // 102: invokevirtual net/minecraft/world/entity/Entity.setYHeadRot (F)V
      // 105: aload 20
      // 107: iload 14
      // 109: sipush 360
      // 10c: imul
      // 10d: i2f
      // 10e: ldc 256.0
      // 110: fdiv
      // 111: invokevirtual net/minecraft/world/entity/Entity.setYBodyRot (F)V
      // 114: aload 20
      // 116: iload 4
      // 118: invokevirtual net/minecraft/world/entity/Entity.setId (I)V
      // 11b: aload 20
      // 11d: aload 5
      // 11f: invokevirtual net/minecraft/world/entity/Entity.setUUID (Ljava/util/UUID;)V
      // 122: aload 1
      // 123: iload 4
      // 125: aload 20
      // 127: invokevirtual net/minecraft/client/multiplayer/ClientLevel.putNonPlayerEntity (ILnet/minecraft/world/entity/Entity;)V
      // 12a: aload 20
      // 12c: iload 15
      // 12e: i2d
      // 12f: ldc2_w 8000.0
      // 132: ddiv
      // 133: iload 16
      // 135: i2d
      // 136: ldc2_w 8000.0
      // 139: ddiv
      // 13a: iload 17
      // 13c: i2d
      // 13d: ldc2_w 8000.0
      // 140: ddiv
      // 141: invokevirtual net/minecraft/world/entity/Entity.lerpMotion (DDD)V
      // 144: new net/minecraft/network/FriendlyByteBuf
      // 147: dup
      // 148: aload 18
      // 14a: invokespecial net/minecraft/network/FriendlyByteBuf.<init> (Lio/netty/buffer/ByteBuf;)V
      // 14d: astore 21
      // 14f: nop
      // 150: aload 20
      // 152: instanceof net/minecraftforge/entity/IEntityAdditionalSpawnData
      // 155: ifeq 160
      // 158: aload 20
      // 15a: checkcast net/minecraftforge/entity/IEntityAdditionalSpawnData
      // 15d: goto 161
      // 160: aconst_null
      // 161: dup
      // 162: ifnull 16f
      // 165: aload 21
      // 167: invokeinterface net/minecraftforge/entity/IEntityAdditionalSpawnData.readSpawnData (Lnet/minecraft/network/FriendlyByteBuf;)V 2
      // 16c: goto 170
      // 16f: pop
      // 170: aload 21
      // 172: invokevirtual net/minecraft/network/FriendlyByteBuf.release ()Z
      // 175: pop
      // 176: goto 184
      // 179: astore 22
      // 17b: aload 21
      // 17d: invokevirtual net/minecraft/network/FriendlyByteBuf.release ()Z
      // 180: pop
      // 181: aload 22
      // 183: athrow
      // 184: aload 19
      // 186: checkcast java/util/Collection
      // 189: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 18e: ifne 195
      // 191: bipush 1
      // 192: goto 196
      // 195: bipush 0
      // 196: ifeq 01f
      // 199: aload 20
      // 19b: invokevirtual net/minecraft/world/entity/Entity.getEntityData ()Lnet/minecraft/network/syncher/SynchedEntityData
      // 19e: aload 19
      // 1a0: checkcast java/util/List
      // 1a3: invokevirtual net/minecraft/network/syncher/SynchedEntityData.assignValues (Ljava/util/List;)V
      // 1a6: goto 01f
      // 1a9: return
   }
}
