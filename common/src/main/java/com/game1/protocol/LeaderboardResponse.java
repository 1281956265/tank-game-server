package com.game1.protocol;

import com.zfoo.protocol.anno.Protocol;
import java.util.List;

@Protocol(id = 8107)
public record LeaderboardResponse(List<RankEntry> entries) { }
