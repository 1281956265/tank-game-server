package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;

@Protocol(id = 8106)
public record ProfileResponse(long playerId, String name, int revision, String data, int bestScore, int itemCount) { }
