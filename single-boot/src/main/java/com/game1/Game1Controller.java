package com.game1;

import com.game1.protocol.*;
import com.zfoo.net.NetContext;
import com.zfoo.net.anno.PacketReceiver;
import com.zfoo.net.session.Session;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class Game1Controller {
    private final ProfileStore store;

    public Game1Controller(ProfileStore store) { this.store = store; }

    @FunctionalInterface
    private interface Action { Object run() throws IOException; }

    private void reply(Session session, Action action) {
        Object result;
        try {
            result = action.run();
        } catch (IllegalArgumentException ex) {
            result = new FailureResponse(ex.getMessage());
        } catch (IOException ex) {
            result = new FailureResponse("Could not persist player");
        }
        NetContext.getRouter().send(session, result);
    }

    @PacketReceiver
    public void atGuestLoginRequest(Session session, GuestLoginRequest request) {
        reply(session, () -> {
            if (session.getUid() != 0) throw new IllegalArgumentException("Already logged in");
            var profile = store.login(request.name());
            session.setUid(profile.playerId());
            return profile;
        });
    }

    @PacketReceiver
    public void atReadProfileRequest(Session session, ReadProfileRequest request) {
        reply(session, () -> store.read(session.getUid()));
    }

    @PacketReceiver
    public void atSaveProfileRequest(Session session, SaveProfileRequest request) {
        reply(session, () -> store.save(session.getUid(), request));
    }

    @PacketReceiver
    public void atSubmitScoreRequest(Session session, SubmitScoreRequest request) {
        reply(session, () -> store.score(session.getUid(), request.score()));
    }

    @PacketReceiver
    public void atLeaderboardRequest(Session session, LeaderboardRequest request) {
        reply(session, () -> store.ranks(session.getUid()));
    }
}
