package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;

@Protocol(id = 8101)
public record GuestLoginRequest(String name) { }
