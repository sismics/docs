package com.sismics.docs.rest.util;

import com.sismics.docs.core.dao.TagDao;
import com.sismics.docs.core.dao.criteria.DocumentCriteria;
import com.sismics.docs.core.dao.criteria.TagCriteria;
import com.sismics.docs.core.dao.dto.TagDto;
import com.sismics.docs.core.model.jpa.Tag;
import com.sismics.docs.core.model.jpa.User;
import com.sismics.docs.rest.BaseTransactionalTest;
import com.sismics.util.mime.MimeType;
import org.apache.poi.ss.formula.functions.T;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TestDocumentSearchCriteriaUtil extends BaseTransactionalTest {

    @Test
    public void testHttpParamsBy() throws Exception {
        User user = createUser("user1");

        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                "user1",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getCreatorId(), user.getId());

        documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                "missing",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertNotNull(documentCriteria.getCreatorId());
    }

    @Test
    public void testHttpParamsCreatedAfter()  {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                "2022-03-27",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getCreateDateMin(), new DateTime(2022, 3, 27, 0, 0, 0).toDate());
    }

    @Test
    public void testHttpParamsCreatedBefore() {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                "2022-03-27",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getCreateDateMax(), new DateTime(2022, 3, 27, 0, 0, 0).toDate());
    }

    @Test
    public void testHttpParamsFull() {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                "full",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getFullSearch(), "full");
    }

    @Test
    public void testHttpParamsLang() {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                "fra",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getLanguage(), "fra");

        documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                "unknown",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertNotNull(documentCriteria.getLanguage());
        Assert.assertNotEquals(documentCriteria.getLanguage(), "unknown");
    }

    @Test
    public void testHttpParamsMime() {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                MimeType.IMAGE_GIF,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getMimeType(), MimeType.IMAGE_GIF);
    }

    @Test
    public void testHttpParamsShared() {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertTrue(documentCriteria.getShared());
    }

    @Test
    public void testHttpParamsSimple()  {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "simple",
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getSimpleSearch(), "simple");
    }

    @Test
    public void testHttpParamsTag() throws Exception {
        TagDao tagDao = new TagDao();

        User user = createUser("user1");
        Tag tag1 = new Tag();
        tag1.setName("tag1");
        tag1.setColor("#bbb");
        tag1.setUserId(user.getId());
        tagDao.create(tag1, user.getId());

        Tag tag2 = new Tag();
        tag2.setName("tag2");
        tag2.setColor("#bbb");
        tag2.setUserId(user.getId());
        tagDao.create(tag2, user.getId());

        Tag tag3 = new Tag();
        tag3.setName("tag3");
        tag3.setColor("#bbb");
        tag3.setUserId(user.getId());
        tag3.setParentId(tag2.getId());
        tagDao.create(tag3, user.getId());

        DocumentCriteria documentCriteria = new DocumentCriteria();
        List<TagDto> allTagDtoList = tagDao.findByCriteria(new TagCriteria(), null);
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "tag1",
                null,
                null,
                null,
                null,
                null,
                allTagDtoList
        );
        Assert.assertEquals(documentCriteria.getTagIdList(), List.of(Collections.singletonList(tag1.getId())));

        documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "tag2",
                null,
                null,
                null,
                null,
                null,
                allTagDtoList
        );
        Assert.assertEquals(documentCriteria.getTagIdList(), List.of(List.of(tag2.getId(), tag3.getId())));
    }

    @Test
    public void testHttpParamsNotTag() throws Exception {
        TagDao tagDao = new TagDao();

        User user = createUser("user1");
        Tag tag1 = new Tag();
        tag1.setName("tag1");
        tag1.setColor("#bbb");
        tag1.setUserId(user.getId());
        tagDao.create(tag1, user.getId());

        Tag tag2 = new Tag();
        tag2.setName("tag2");
        tag2.setColor("#bbb");
        tag2.setUserId(user.getId());
        tagDao.create(tag2, user.getId());

        Tag tag3 = new Tag();
        tag3.setName("tag3");
        tag3.setColor("#bbb");
        tag3.setUserId(user.getId());
        tag3.setParentId(tag2.getId());
        tagDao.create(tag3, user.getId());

        DocumentCriteria documentCriteria = new DocumentCriteria();
        List<TagDto> allTagDtoList = tagDao.findByCriteria(new TagCriteria(), null);
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "tag1",
                null,
                null,
                null,
                null,
                allTagDtoList
        );
        Assert.assertEquals(documentCriteria.getExcludedTagIdList(), List.of(Collections.singletonList(tag1.getId())));

        documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "tag2",
                null,
                null,
                null,
                null,
                allTagDtoList
        );
        Assert.assertEquals(documentCriteria.getExcludedTagIdList(), List.of(List.of(tag2.getId(), tag3.getId())));
    }

    @Test
    public void testHttpParamsTitle()  {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "title1,title2",
                null,
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getTitleList(), Arrays.asList(new String[]{"title1", "title2"}));
    }

    @Test
    public void testHttpParamsUpdatedAfter()  {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "2022-03-27",
                null,
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getUpdateDateMin(), new DateTime(2022, 3, 27, 0, 0, 0).toDate());
    }

    @Test
    public void testHttpParamsUpdatedBefore()  {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "2022-03-27",
                null,
                null
        );
        Assert.assertEquals(documentCriteria.getUpdateDateMax(), new DateTime(2022, 3, 27, 0, 0, 0).toDate());
    }

    @Test
    public void testHttpParamsWorkflow()  {
        DocumentCriteria documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "me",
                null
        );
        Assert.assertTrue(documentCriteria.getActiveRoute());
    }

    @Test
    public void testSearchDatesInClientTimezone() {
        // East of UTC: a document dated 2026-10-28 in Auckland is stored as
        // 2026-10-27T11:00:00Z, so at:2026-10-28 must start at that instant
        DocumentCriteria documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "at:2026-10-28", null, "Pacific/Auckland");
        Assert.assertEquals(documentCriteria.getCreateDateMin(),
                new DateTime(2026, 10, 28, 0, 0, 0, DateTimeZone.forID("Pacific/Auckland")).toDate());
        Assert.assertEquals(documentCriteria.getCreateDateMax(),
                new DateTime(2026, 10, 29, 0, 0, 0, DateTimeZone.forID("Pacific/Auckland")).minusSeconds(1).toDate());

        // West of UTC, the mirror case for after:/before: on the same day
        documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "after:2026-10-28 before:2026-10-28", null, "America/New_York");
        Assert.assertEquals(documentCriteria.getCreateDateMin(),
                new DateTime(2026, 10, 28, 0, 0, 0, DateTimeZone.forID("America/New_York")).toDate());
        Assert.assertEquals(documentCriteria.getCreateDateMax(),
                new DateTime(2026, 10, 28, 0, 0, 0, DateTimeZone.forID("America/New_York")).toDate());

        // HTTP params follow the same rule
        documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria, null, "2026-10-28", "2026-10-28", null, null, null,
                null, null, null, null, null, null, null, null, null, "Pacific/Auckland");
        Assert.assertEquals(documentCriteria.getCreateDateMin(),
                new DateTime(2026, 10, 28, 0, 0, 0, DateTimeZone.forID("Pacific/Auckland")).toDate());
        Assert.assertEquals(documentCriteria.getCreateDateMax(),
                new DateTime(2026, 10, 28, 0, 0, 0, DateTimeZone.forID("Pacific/Auckland")).toDate());

        // An unknown zone falls back to the server zone instead of failing
        documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "at:2026-10-28", null, "Not/AZone");
        Assert.assertEquals(documentCriteria.getCreateDateMin(),
                new DateTime(2026, 10, 28, 0, 0, 0).toDate());
    }

    @Test
    public void testSearchDatesOnDstGapDay() {
        // Some zones spring forward at midnight, so local midnight does not
        // exist that day. The search day must start at the first instant
        // that does exist (01:00 local), and end just before the next
        // civil day starts -- not 24h after the shifted start.
        // America/Sao_Paulo 2018-11-04: 00:00 jumps to 01:00 (-02:00),
        // so the day runs 2018-11-04T03:00:00Z to 2018-11-05T01:59:59Z.
        DocumentCriteria documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "at:2018-11-04", null, "America/Sao_Paulo");
        Assert.assertEquals(new DateTime(2018, 11, 4, 3, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMin());
        Assert.assertEquals(new DateTime(2018, 11, 5, 1, 59, 59, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMax());

        // America/Havana 2026-03-08: 00:00 jumps to 01:00 (-04:00)
        documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "at:2026-03-08", null, "America/Havana");
        Assert.assertEquals(new DateTime(2026, 3, 8, 5, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMin());
        Assert.assertEquals(new DateTime(2026, 3, 9, 3, 59, 59, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMax());

        // Africa/Cairo 2026-04-24: 00:00 jumps to 01:00 (+03:00)
        documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "uat:2026-04-24", null, "Africa/Cairo");
        Assert.assertEquals(new DateTime(2026, 4, 23, 22, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getUpdateDateMin());
        Assert.assertEquals(new DateTime(2026, 4, 24, 20, 59, 59, DateTimeZone.UTC).toDate(),
                documentCriteria.getUpdateDateMax());

        // after:/before: and the HTTP parameters on a gap day too
        documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "after:2018-11-04 before:2018-11-04", null, "America/Sao_Paulo");
        Assert.assertEquals(new DateTime(2018, 11, 4, 3, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMin());
        Assert.assertEquals(new DateTime(2018, 11, 4, 3, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMax());

        documentCriteria = new DocumentCriteria();
        DocumentSearchCriteriaUtil.addHttpSearchParams(
                documentCriteria, null, "2018-11-04", "2018-11-04", null, null, null,
                null, null, null, null, null, null, null, null, null, "America/Sao_Paulo");
        Assert.assertEquals(new DateTime(2018, 11, 4, 3, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMin());
        Assert.assertEquals(new DateTime(2018, 11, 4, 3, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMax());

        // A month containing a gap day still ends at the next civil month
        documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "at:2018-11", null, "America/Sao_Paulo");
        Assert.assertEquals(new DateTime(2018, 11, 1, 3, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMin());
        Assert.assertEquals(new DateTime(2018, 12, 1, 1, 59, 59, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMax());
    }

    @Test
    public void testSearchDatesOnNormalDayAfterDstGap() {
        // The day after the Sao Paulo gap is a normal 24h day at -02:00:
        // 2018-11-05T02:00:00Z to 2018-11-06T01:59:59Z.
        DocumentCriteria documentCriteria = DocumentSearchCriteriaUtil.parseSearchQuery(
                "at:2018-11-05", null, "America/Sao_Paulo");
        Assert.assertEquals(new DateTime(2018, 11, 5, 2, 0, 0, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMin());
        Assert.assertEquals(new DateTime(2018, 11, 6, 1, 59, 59, DateTimeZone.UTC).toDate(),
                documentCriteria.getCreateDateMax());
    }
}
