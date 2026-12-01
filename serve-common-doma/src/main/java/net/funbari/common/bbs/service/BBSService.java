package net.funbari.common.bbs.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.seasar.doma.jdbc.Config;

import net.funbari.common.bbs.model.BBSDetailResponse;
import net.funbari.common.bbs.model.BBSResponseAddResponse;
import net.funbari.common.bbs.model.BBSThreadListItem;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.doma.dao.bbs.BBSResponseDao;
import net.funbari.common.doma.dao.bbs.BBSResponseDaoImpl;
import net.funbari.common.doma.dao.bbs.BBSThreadDao;
import net.funbari.common.doma.dao.bbs.BBSThreadDaoImpl;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.doma.entity.bbs.BBSResponseEntity;
import net.funbari.common.doma.entity.bbs.BBSThreadEntity;
import net.funbari.common.doma.spec.bbs.BBSThreadListSpec;
import net.funbari.common.exceptions.BusinessException;

public class BBSService {
    private final BBSThreadDao bbsThreadDao;
    private final BBSResponseDao bbsResponseDao;

    public BBSService(Config domaConfig) {
        this(
                new BBSThreadDaoImpl(Objects.requireNonNull(domaConfig, "domaConfig must not be null")),
                new BBSResponseDaoImpl(domaConfig));
    }

    public BBSService(BBSThreadDao bbsThreadDao, BBSResponseDao bbsResponseDao) {
        this.bbsThreadDao = Objects.requireNonNull(bbsThreadDao, "bbsThreadDao must not be null");
        this.bbsResponseDao = Objects.requireNonNull(bbsResponseDao, "bbsResponseDao must not be null");
    }

    public List<BBSThreadListItem> getThreads(String kind, String status) {
        return bbsThreadDao.selectThreads(kind, status).stream()
                .map(this::toThreadListItem)
                .toList();
    }

    private BBSThreadListItem toThreadListItem(BBSThreadListSpec thread) {
        var item = new BBSThreadListItem();
        item.setThreadId(thread.getThreadId());
        item.setRequestKind(thread.getRequestKind());
        item.setTitle(thread.getTitle());
        item.setStatus(thread.getStatus());
        item.setResNum(thread.getResNum());
        item.setUserName(thread.getUserName());
        item.setUpdateTime(thread.getUpdateTime());
        return item;
    }

    public void deleteResponse(int threadId, int responseNo) {
        var deleteResponse = new BBSResponseEntity();
        deleteResponse.setThreadId(threadId);
        deleteResponse.setResponseNo(responseNo);
        if (bbsResponseDao.delete(deleteResponse) != 1) {
            throw new BusinessException(CommonErrors.SQL_DELETE, "BBSレス");
        }

        bbsResponseDao.updateResNum(threadId);
    }

    public void editHeader(int threadId, String title, String status, String kind) {
        var thread = new BBSThreadEntity();
        thread.setThreadId(threadId);
        thread.setTitle(title);
        thread.setStatus(status);
        thread.setRequestKind(kind);
        thread.setUpdateTime(LocalDateTime.now());

        if (bbsThreadDao.updateHeader(thread) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "BBS");
        }
    }

    public BBSThreadEntity editThread(int threadId, String text, String file1, String file2, String file3) {
        var thread = new BBSThreadEntity();
        thread.setThreadId(threadId);
        thread.setText(text);
        thread.setAttachFile1(file1);
        thread.setAttachFile2(file2);
        thread.setAttachFile3(file3);

        if (bbsThreadDao.updateBody(thread) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "BBS");
        }

        return thread;
    }

    public int addThread(AuthUserEntity user, String kind, String title, String text, String file1,
            String file2, String file3) {
        var threadId = this.bbsThreadDao.nextId();

        var addThread = new BBSThreadEntity();
        addThread.setThreadId(threadId);
        addThread.setRequestKind(kind);
        addThread.setTitle(title);
        addThread.setText(text);
        addThread.setPostUserId(user.getUserId());
        addThread.setStatus("active");
        addThread.setResNum(0);
        addThread.setCreateTime(LocalDateTime.now());
        addThread.setLastUserId(user.getUserId());
        addThread.setUpdateTime(addThread.getCreateTime());
        addThread.setAttachFile1(file1);
        addThread.setAttachFile2(file2);
        addThread.setAttachFile3(file3);

        if (bbsThreadDao.insert(addThread) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "BBS");
        }

        return threadId;
    }

    public BBSDetailResponse getDetail(int threadId) {
        var detail = bbsThreadDao.selectDetail(threadId);
        if (detail == null) {
            throw new BusinessException(CommonErrors.SQL_SELECT, "BBS thread");
        }
        var result = new BBSDetailResponse();
        result.setThreadId(detail.getThreadId());
        result.setRequestKind(detail.getRequestKind());
        result.setPostUserId(detail.getPostUserId());
        result.setTitle(detail.getTitle());
        result.setText(detail.getText());
        result.setStatus(detail.getStatus());
        result.setUserName(detail.getUserName());
        result.setAttachFile1(detail.getAttachFile1());
        result.setAttachFile2(detail.getAttachFile2());
        result.setAttachFile3(detail.getAttachFile3());
        result.setCreateTime(detail.getCreateTime());

        for (var resp : bbsResponseDao.selectResponses(threadId)) {
            result.addResponse(resp);
        }

        return result;
    }

    public void deleteThread(int threadId) {
        for (var resp : bbsResponseDao.selectResponses(threadId)) {
            var deleteResp = new BBSResponseEntity();
            deleteResp.setThreadId(threadId);
            deleteResp.setResponseNo(resp.getResponseNo());
            bbsResponseDao.delete(deleteResp);
        }
        var thread = new BBSThreadEntity();
        thread.setThreadId(threadId);
        if (bbsThreadDao.delete(thread) != 1) {
            throw new BusinessException(CommonErrors.SQL_DELETE, "BBS");
        }
    }

    public BBSResponseEntity getResponse(int threadId, int responseNo) {
        return bbsResponseDao.selectById(threadId, responseNo);
    }

    public BBSResponseEntity editResponse(int threadId, int responseNo, String text, String attachFile1,
            String attachFile2, String attachFile3) {
        var editResponse = new BBSResponseEntity();
        editResponse.setThreadId(threadId);
        editResponse.setResponseNo(responseNo);
        editResponse.setText(text);
        editResponse.setAttachFile1(attachFile1);
        editResponse.setAttachFile2(attachFile2);
        editResponse.setAttachFile3(attachFile3);

        if (bbsResponseDao.update(editResponse) != 1) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "BBSレス");
        }

        bbsResponseDao.updateResNum(threadId);

        return editResponse;
    }

    public BBSResponseAddResponse addResponse(int threadId, AuthUserEntity user, String text, String file1, String file2,
            String file3) {
        var responseNo = bbsResponseDao.nextResponseNo(threadId);
        var userId = user.getUserId();
        var addResponse = new BBSResponseEntity();
        addResponse.setThreadId(threadId);
        addResponse.setResponseNo(responseNo);
        addResponse.setText(text);
        addResponse.setPostUserId(userId);
        addResponse.setCreateTime(LocalDateTime.now());
        addResponse.setAttachFile1(file1);
        addResponse.setAttachFile2(file2);
        addResponse.setAttachFile3(file3);

        if (bbsResponseDao.insert(addResponse) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "BBSレス");
        }

        bbsResponseDao.updateResNum(threadId);

        var responseJson = new BBSResponseAddResponse();
        responseJson.setResponseNo(responseNo);
        responseJson.setText(text);
        responseJson.setPostUserId(userId);
        responseJson.setUserName(user.getUserName());
        responseJson.setCreateTime(addResponse.getCreateTime());
        responseJson.setAttachFile1(addResponse.getAttachFile1());
        responseJson.setAttachFile2(addResponse.getAttachFile2());
        responseJson.setAttachFile3(addResponse.getAttachFile3());

        return responseJson;
    }
}
