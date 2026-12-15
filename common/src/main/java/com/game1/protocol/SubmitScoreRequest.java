package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;

@Protocol(id = 8104)
public record SubmitScoreRequest(int score) { }
