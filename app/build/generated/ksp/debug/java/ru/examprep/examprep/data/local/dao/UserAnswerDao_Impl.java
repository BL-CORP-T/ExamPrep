package ru.examprep.examprep.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;
import ru.examprep.examprep.data.local.entity.UserAnswerEntity;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UserAnswerDao_Impl implements UserAnswerDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserAnswerEntity> __insertionAdapterOfUserAnswerEntity;

  public UserAnswerDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserAnswerEntity = new EntityInsertionAdapter<UserAnswerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `user_answers` (`autoId`,`questionId`,`givenAnswer`,`isCorrect`,`answeredAtMillis`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserAnswerEntity entity) {
        statement.bindLong(1, entity.getAutoId());
        statement.bindString(2, entity.getQuestionId());
        statement.bindString(3, entity.getGivenAnswer());
        final int _tmp = entity.isCorrect() ? 1 : 0;
        statement.bindLong(4, _tmp);
        statement.bindLong(5, entity.getAnsweredAtMillis());
      }
    };
  }

  @Override
  public Object insert(final UserAnswerEntity answer,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserAnswerEntity.insert(answer);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object correctCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM user_answers WHERE isCorrect = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object totalCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM user_answers";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<UserAnswerEntity>> observeAll() {
    final String _sql = "SELECT * FROM user_answers ORDER BY answeredAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"user_answers"}, new Callable<List<UserAnswerEntity>>() {
      @Override
      @NonNull
      public List<UserAnswerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAutoId = CursorUtil.getColumnIndexOrThrow(_cursor, "autoId");
          final int _cursorIndexOfQuestionId = CursorUtil.getColumnIndexOrThrow(_cursor, "questionId");
          final int _cursorIndexOfGivenAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "givenAnswer");
          final int _cursorIndexOfIsCorrect = CursorUtil.getColumnIndexOrThrow(_cursor, "isCorrect");
          final int _cursorIndexOfAnsweredAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "answeredAtMillis");
          final List<UserAnswerEntity> _result = new ArrayList<UserAnswerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserAnswerEntity _item;
            final long _tmpAutoId;
            _tmpAutoId = _cursor.getLong(_cursorIndexOfAutoId);
            final String _tmpQuestionId;
            _tmpQuestionId = _cursor.getString(_cursorIndexOfQuestionId);
            final String _tmpGivenAnswer;
            _tmpGivenAnswer = _cursor.getString(_cursorIndexOfGivenAnswer);
            final boolean _tmpIsCorrect;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCorrect);
            _tmpIsCorrect = _tmp != 0;
            final long _tmpAnsweredAtMillis;
            _tmpAnsweredAtMillis = _cursor.getLong(_cursorIndexOfAnsweredAtMillis);
            _item = new UserAnswerEntity(_tmpAutoId,_tmpQuestionId,_tmpGivenAnswer,_tmpIsCorrect,_tmpAnsweredAtMillis);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAnswersForQuestions(final List<String> questionIds,
      final Continuation<? super List<UserAnswerEntity>> $completion) {
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT * FROM user_answers WHERE questionId IN (");
    final int _inputSize = questionIds.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(") ORDER BY answeredAtMillis DESC");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (String _item : questionIds) {
      _statement.bindString(_argIndex, _item);
      _argIndex++;
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UserAnswerEntity>>() {
      @Override
      @NonNull
      public List<UserAnswerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAutoId = CursorUtil.getColumnIndexOrThrow(_cursor, "autoId");
          final int _cursorIndexOfQuestionId = CursorUtil.getColumnIndexOrThrow(_cursor, "questionId");
          final int _cursorIndexOfGivenAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "givenAnswer");
          final int _cursorIndexOfIsCorrect = CursorUtil.getColumnIndexOrThrow(_cursor, "isCorrect");
          final int _cursorIndexOfAnsweredAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "answeredAtMillis");
          final List<UserAnswerEntity> _result = new ArrayList<UserAnswerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserAnswerEntity _item_1;
            final long _tmpAutoId;
            _tmpAutoId = _cursor.getLong(_cursorIndexOfAutoId);
            final String _tmpQuestionId;
            _tmpQuestionId = _cursor.getString(_cursorIndexOfQuestionId);
            final String _tmpGivenAnswer;
            _tmpGivenAnswer = _cursor.getString(_cursorIndexOfGivenAnswer);
            final boolean _tmpIsCorrect;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCorrect);
            _tmpIsCorrect = _tmp != 0;
            final long _tmpAnsweredAtMillis;
            _tmpAnsweredAtMillis = _cursor.getLong(_cursorIndexOfAnsweredAtMillis);
            _item_1 = new UserAnswerEntity(_tmpAutoId,_tmpQuestionId,_tmpGivenAnswer,_tmpIsCorrect,_tmpAnsweredAtMillis);
            _result.add(_item_1);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object distinctAnsweredDates(final Continuation<? super List<String>> $completion) {
    final String _sql = "SELECT DISTINCT date(answeredAtMillis / 1000, 'unixepoch') FROM user_answers ORDER BY 1 DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            final String _tmp;
            _tmp = _cursor.getString(0);
            _item = _tmp;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
