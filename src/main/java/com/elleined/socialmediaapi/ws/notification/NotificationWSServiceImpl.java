package com.elleined.socialmediaapi.ws.notification;

import com.elleined.socialmediaapi.dto.notification.NotificationDTO;
import com.elleined.socialmediaapi.dto.notification.follow.FollowerNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.friend.FriendRequestNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.main.CommentNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.main.ReplyNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.mention.CommentMentionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.mention.PostMentionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.mention.ReplyMentionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.mention.StoryMentionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.post.SharedPostNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.reaction.CommentReactionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.reaction.NoteReactionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.reaction.PostReactionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.reaction.ReplyReactionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.reaction.StoryReactionNotificationDTO;
import com.elleined.socialmediaapi.dto.notification.vote.VoteNotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationWSServiceImpl implements NotificationWSService {
    private static final String NOTIFICATION_DESTINATION_PREFIX = "/sma-notification/users/";

    private final SimpMessagingTemplate simpMessagingTemplate;

    private void sendNotification(NotificationDTO notificationDTO, String label) {
        if (notificationDTO.isRead()) {
            return;
        }
        String destination = NOTIFICATION_DESTINATION_PREFIX + notificationDTO.getReceiverId();
        simpMessagingTemplate.convertAndSend(destination, notificationDTO);
        log.debug("Broadcasting {} notification success", label);
    }

    @Override
    public void notifyOnComment(CommentNotificationDTO dto) {
        sendNotification(dto, "comment");
    }

    @Override
    public void notifyOnReply(ReplyNotificationDTO dto) {
        sendNotification(dto, "reply");
    }

    @Override
    public void notifyOnReaction(PostReactionNotificationDTO dto) {
        sendNotification(dto, "post reaction");
    }

    @Override
    public void notifyOnReaction(CommentReactionNotificationDTO dto) {
        sendNotification(dto, "comment reaction");
    }

    @Override
    public void notifyOnReaction(ReplyReactionNotificationDTO dto) {
        sendNotification(dto, "reply reaction");
    }

    @Override
    public void notifyOnReaction(StoryReactionNotificationDTO dto) {
        sendNotification(dto, "story reaction");
    }

    @Override
    public void notifyOnReaction(NoteReactionNotificationDTO dto) {
        sendNotification(dto, "note reaction");
    }

    @Override
    public void notifyOnMentioned(PostMentionNotificationDTO dto) {
        sendNotification(dto, "post mention");
    }

    @Override
    public void notifyOnMentioned(CommentMentionNotificationDTO dto) {
        sendNotification(dto, "comment mention");
    }

    @Override
    public void notifyOnMentioned(ReplyMentionNotificationDTO dto) {
        sendNotification(dto, "reply mention");
    }

    @Override
    public void notifyOnMentioned(StoryMentionNotificationDTO dto) {
        sendNotification(dto, "story mention");
    }

    @Override
    public void notifyOnVote(VoteNotificationDTO dto) {
        sendNotification(dto, "vote");
    }

    @Override
    public void notifyOnShare(SharedPostNotificationDTO dto) {
        sendNotification(dto, "sharedPost");
    }

    @Override
    public void notifyOnFollow(FollowerNotificationDTO dto) {
        sendNotification(dto, "follower");
    }

    @Override
    public void notifyOnReceiveFriendRequest(FriendRequestNotificationDTO dto) {
        sendNotification(dto, "receive friend request");
    }

    @Override
    public void notifyOnAcceptFriendRequest(FriendRequestNotificationDTO dto) {
        sendNotification(dto, "accepted friend request");
    }
}
