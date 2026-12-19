package org.schabi.newpipe.extractor.velune;

import javax.annotation.Nonnull;

public final class VeluneSponsorBlockSegment {
    private final String category;
    private final double startTime;
    private final double endTime;

    public VeluneSponsorBlockSegment(@Nonnull final String category, final double startTime, final double endTime) {
        this.category = category;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Nonnull
    public String getCategory() {
        return category;
    }

    public double getStartTime() {
        return startTime;
    }

    public double getEndTime() {
        return endTime;
    }
}
