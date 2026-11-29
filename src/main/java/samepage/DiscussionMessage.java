package samepage;

import java.sql.Timestamp;

public class DiscussionMessage {
    private int messageId;
    private int threadId;
    private int authorId;
    private String authorUsername;
    private String content;
    private Timestamp createdAt;
    private boolean hidden;
    private Integer spoilerSeason;
    private String spoilerUnit;

    public DiscussionMessage(
            int messageId,
            int threadId,
            int authorId,
            String authorUsername,
            String content,
            Timestamp createdAt,
            boolean hidden,
            Integer spoilerSeason,
            String spoilerUnit) {

        this.messageId = messageId;
        this.threadId = threadId;
        this.authorId = authorId;
        this.authorUsername = authorUsername;
        this.content = content;
        this.createdAt = createdAt;
        this.hidden = hidden;
        this.spoilerSeason = spoilerSeason;
        this.spoilerUnit = spoilerUnit;
    }

    public int getMessageId() {
        return messageId;
    }

    public int getThreadId() {
        return threadId;
    }

    public int getAuthorId() {
        return authorId;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public String getContent() {
        return content;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public boolean isHidden() {
        return hidden;
    }

    public Integer getSpoilerSeason() {
        return spoilerSeason;
    }

    public String getSpoilerUnit() {
        return spoilerUnit;
    }
}