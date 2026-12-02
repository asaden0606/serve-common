package net.funbari.common.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.UnsupportedEncodingException;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;

public class CSVUtils {
    /**
     * CSV書き込みクラスを生成するメソッド
     * @param inFilePath 対象ファイル
     * @return CSV書き込みクラス
     */
    public static CSVWriter writer(String inFilePath) {
        try {
            var osw = new OutputStreamWriter(new FileOutputStream(inFilePath), "SJIS");
            return new CSVWriter(osw);
        } catch (UnsupportedEncodingException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        } catch (FileNotFoundException ex) {
            throw new BusinessException(CommonErrors.FILE_NOT_FOUND, ex);
        }
    }

    public static CSVWriter writer(OutputStream stream) {
        try {
            var osw = new OutputStreamWriter(stream, "SJIS");
            return new CSVWriter(osw);
        } catch (UnsupportedEncodingException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        }
    }

    /**
     * CSV読み込みクラスを生成するメソッド
     * @param inFilePath 対象ファイル
     * @return CSV読み込みクラス
     */
    public static CSVReader reader(String inFilePath) {
        try {
            return new CSVReader(new InputStreamReader(new FileInputStream(new File(inFilePath)), "SJIS"));
        } catch (FileNotFoundException ex) {
            throw new BusinessException(CommonErrors.FILE_OPEN, ex);
        } catch (UnsupportedEncodingException ex) {
            throw new BusinessException(CommonErrors.FILE_READ, ex);
        }
    }

    public static CSVReader reader(Reader reader) {
        return new CSVReader(reader);
    }

    /**
     * CSV読み込みクラスを生成するメソッド
     * @param inStream 対象ストリーム
     * @return CSV読み込みクラス
     */
    public static CSVReader reader(InputStream inStream) {
        try {
            return new CSVReader(new InputStreamReader(inStream, "SJIS"));
        } catch (UnsupportedEncodingException ex) {
            throw new BusinessException(CommonErrors.FILE_READ, ex);
        }
    }

    public static CSVReader reader(InputStream inStream, String inEncode) {
        try {
            return new CSVReader(new InputStreamReader(inStream, inEncode));
        } catch (UnsupportedEncodingException ex) {
            throw new BusinessException(CommonErrors.FILE_READ, ex);
        }
    }
}
