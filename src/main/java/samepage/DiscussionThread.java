package samepage;

public class DiscussionThread {
    private int threadId;
    private int groupId;
    private int mediaId;
    private String title;
    private int creatorId;
    private String creatorUsername;
    private String topic;
    private boolean spoiler;
    private Integer spoilerSeason;
    private String spoilerUnit;

    public DiscussionThread(
            int threadId,
            int groupId,
            int mediaId,
            String title,
            int creatorId,
            String creatorUsername,
            String topic,
            boolean spoiler,
            Integer spoilerSeason,
            String spoilerUnit) {

        this.threadId = threadId;
        this.groupId = groupId;
        this.mediaId = mediaId;
        this.title = title;
        this.creatorId = creatorId;
        this.creatorUsername = creatorUsername;
        this.topic = topic;
        this.spoiler = spoiler;
        this.spoilerSeason = spoilerSeason;
        this.spoilerUnit = spoilerUnit;
    }

    public int getThreadId() {
        return threadId;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getMediaId() {
        return mediaId;
    }

    public String getTitle() {
        return title;
    }

    public int getCreatorId() {
        return creatorId;
    }

    public String getCreatorUsername() {
        return creatorUsername;
    }

    public String getTopic() {
        return topic;
    }

    public boolean isSpoiler() {
        return spoiler;
    }

    public Integer getSpoilerSeason() {
        return spoilerSeason;
    }

    public String getSpoilerUnit() {
        return spoilerUnit;
    }
}