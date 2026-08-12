package org.iflytek.system.service.matching;

/** A normalized skill together with the resume text that proves it. */
public record SkillEvidence(String skill, String source, String evidence, int confidence)
{
}
