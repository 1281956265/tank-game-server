package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;

@Protocol(id = 8108)
public record RankEntry(String name, int bestScore) { }
