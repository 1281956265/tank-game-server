package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;

@Protocol(id = 8103)
public record SaveProfileRequest(int revision, String data) { }
