package com.trezzo.giveaway.helper;

import com.trezzo.giveaway.repository.RepoParticipantOwn;

public interface OnWinnerListener {
    void onWinnerFound(RepoParticipantOwn repoParticipantOwn);
}
