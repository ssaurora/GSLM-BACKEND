package com.datascenecontainer.asset;

import com.alibaba.fastjson.JSONObject;
import com.datascenecontainer.asset.application.UploadTaskInfo;
import com.datascenecontainer.asset.application.impl.AssetApplicationServiceImpl;
import com.datascenecontainer.asset.application.impl.AssetTagApplicationServiceImpl;
import com.datascenecontainer.asset.application.impl.AssetUploadApplicationServiceImpl;
import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.vo.Tag;
import com.datascenecontainer.asset.domain.vo.TagType;
import com.datascenecontainer.asset.domain.port.AssetRepository;
import com.datascenecontainer.asset.domain.port.ObjectStorage;
import com.datascenecontainer.asset.domain.port.UploadTaskRepository;
import com.datascenecontainer.asset.testdoubles.InMemoryAssetRepository;
import com.datascenecontainer.asset.testdoubles.InMemoryObjectStorage;
import com.datascenecontainer.asset.testdoubles.InMemoryUploadTaskRepository;
import com.datascenecontainer.asset.domain.model.SysUploadTask;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class AssetUseCaseTest {

    @Test
    void initMergeAndCompleteUploadWorks() {
        AssetRepository assetRepository = new InMemoryAssetRepository();
        UploadTaskRepository uploadTaskRepository = new InMemoryUploadTaskRepository();
        ObjectStorage objectStorage = new InMemoryObjectStorage();

        AssetUploadApplicationServiceImpl uploadService =
                new AssetUploadApplicationServiceImpl(uploadTaskRepository, assetRepository, objectStorage);
        AssetApplicationServiceImpl assetService =
                new AssetApplicationServiceImpl(assetRepository, uploadTaskRepository, objectStorage);

        String userId = "u1";
        String identifier = "md5-abc";

        UploadTaskInfo taskInfo = uploadService.initTask(
                userId,
                identifier,
                10L,
                5L,
                "demo.txt",
                null,
                null
        );
        assertNotNull(taskInfo);
        assertNotNull(taskInfo.getTask());

        SysUploadTask task = taskInfo.getTask();
        assertNotNull(task);

        uploadService.merge(userId, identifier);
        assertTrue(uploadTaskRepository.isFinished(userId, identifier));

        String fileId = assetService.completeUpload(userId, task.getId(), null, false, true);
        assertNotNull(fileId);

        JSONObject fileInfo = assetService.getFileInfo(fileId);
        assertEquals("demo.txt", fileInfo.getString("name"));
    }

    @Test
    void tagOperationsWork() {
        AssetRepository assetRepository = new InMemoryAssetRepository();
        UploadTaskRepository uploadTaskRepository = new InMemoryUploadTaskRepository();
        ObjectStorage objectStorage = new InMemoryObjectStorage();

        AssetUploadApplicationServiceImpl uploadService =
                new AssetUploadApplicationServiceImpl(uploadTaskRepository, assetRepository, objectStorage);
        AssetApplicationServiceImpl assetService =
                new AssetApplicationServiceImpl(assetRepository, uploadTaskRepository, objectStorage);
        AssetTagApplicationServiceImpl tagService = new AssetTagApplicationServiceImpl(assetRepository);

        String userId = "u2";
        String identifier = "md5-def";
        UploadTaskInfo taskInfo = uploadService.initTask(
                userId,
                identifier,
                1L,
                1L,
                "a.zip",
                null,
                null
        );

        SysUploadTask task = taskInfo.getTask();
        String assetId = assetService.completeUpload(userId, task.getId(), null, false, true);

        tagService.updateFileTag(
                userId,
                assetId,
                "t1",
                Arrays.asList("l1", "l2"),
                Arrays.asList("a1"),
                Arrays.asList("o1")
        );

        Asset tagged = tagService.getFileTag(assetId);
        assertEquals("t1", tagged.getTags().stream()
                .filter(t -> t.type() == TagType.TYPE)
                .map(Tag::value)
                .findFirst()
                .orElse(null));
    }
}
