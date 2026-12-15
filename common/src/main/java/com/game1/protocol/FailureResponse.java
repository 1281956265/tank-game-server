package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;

@Protocol(id = 8109)
public record FailureResponse(String reason) { }
