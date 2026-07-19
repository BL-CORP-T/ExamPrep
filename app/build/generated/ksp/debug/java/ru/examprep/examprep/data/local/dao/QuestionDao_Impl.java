package ru.examprep.examprep.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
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
import ru.examprep.examprep.data.local.entity.QuestionEntity;
import ru.examprep.examprep.data.local.entity.StringListConverter;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class QuestionDao_Impl implements QuestionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<QuestionEntity> __insertionAdapterOfQuestionEntity;

  private final StringListConverter __stringListConverter = new StringListConverter();

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public QuestionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQuestionEntity = new EntityInsertionAdapter<QuestionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `questions` (`id`,`topicId`,`examType`,`text`,`imageUrl`,`optionIds`,`optionTexts`,`correctOptionId`,`correctShortAnswer`,`explanation`,`difficulty`,`updatedAtMillis`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuestionEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTopicId());
        statement.bindString(3, entity.getExamType());
        statement.bindString(4, entity.getText());
        if (entity.getImageUrl() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getImageUrl());
        }
        final String _tmp = __stringListConverter.fromList(entity.getOptionIds());
        statement.bindString(6, _tmp);
        final String _tmp_1 = __stringListConverter.fromList(entity.getOptionTexts());
        statement.bindString(7, _tmp_1);
        if (entity.getCorrectOptionId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getCorrectOptionId());
        }
        if (entity.getCorrectShortAnswer() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCorrectShortAnswer());
        }
        statement.bindString(10, entity.getExplanation());
        statement.bindLong(11, entity.getDifficulty());
        statement.bindLong(12, entity.getUpdatedAtMillis());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questions";
        return _query;
      }
    };
  }

  @Override
  public Object upsertAll(final List<QuestionEntity> questions,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuestionEntity.insert(questions);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getByTopic(final String topicId,
      final Continuation<? super List<QuestionEntity>> $completion) {
    final String _sql = "SELECT * FROM questions WHERE topicId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, topicId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuestionEntity>>() {
      @Override
      @NonNull
      public List<QuestionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTopicId = CursorUtil.getColumnIndexOrThrow(_cursor, "topicId");
          final int _cursorIndexOfExamType = CursorUtil.getColumnIndexOrThrow(_cursor, "examType");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfOptionIds = CursorUtil.getColumnIndexOrThrow(_cursor, "optionIds");
          final int _cursorIndexOfOptionTexts = CursorUtil.getColumnIndexOrThrow(_cursor, "optionTexts");
          final int _cursorIndexOfCorrectOptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOptionId");
          final int _cursorIndexOfCorrectShortAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "correctShortAnswer");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTopicId;
            _tmpTopicId = _cursor.getString(_cursorIndexOfTopicId);
            final String _tmpExamType;
            _tmpExamType = _cursor.getString(_cursorIndexOfExamType);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final List<String> _tmpOptionIds;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfOptionIds);
            _tmpOptionIds = __stringListConverter.toList(_tmp);
            final List<String> _tmpOptionTexts;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfOptionTexts);
            _tmpOptionTexts = __stringListConverter.toList(_tmp_1);
            final String _tmpCorrectOptionId;
            if (_cursor.isNull(_cursorIndexOfCorrectOptionId)) {
              _tmpCorrectOptionId = null;
            } else {
              _tmpCorrectOptionId = _cursor.getString(_cursorIndexOfCorrectOptionId);
            }
            final String _tmpCorrectShortAnswer;
            if (_cursor.isNull(_cursorIndexOfCorrectShortAnswer)) {
              _tmpCorrectShortAnswer = null;
            } else {
              _tmpCorrectShortAnswer = _cursor.getString(_cursorIndexOfCorrectShortAnswer);
            }
            final String _tmpExplanation;
            _tmpExplanation = _cursor.getString(_cursorIndexOfExplanation);
            final int _tmpDifficulty;
            _tmpDifficulty = _cursor.getInt(_cursorIndexOfDifficulty);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item = new QuestionEntity(_tmpId,_tmpTopicId,_tmpExamType,_tmpText,_tmpImageUrl,_tmpOptionIds,_tmpOptionTexts,_tmpCorrectOptionId,_tmpCorrectShortAnswer,_tmpExplanation,_tmpDifficulty,_tmpUpdatedAtMillis);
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

  @Override
  public Object getRandom(final String examType, final int limit,
      final Continuation<? super List<QuestionEntity>> $completion) {
    final String _sql = "SELECT * FROM questions WHERE examType = ? ORDER BY RANDOM() LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, examType);
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuestionEntity>>() {
      @Override
      @NonNull
      public List<QuestionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTopicId = CursorUtil.getColumnIndexOrThrow(_cursor, "topicId");
          final int _cursorIndexOfExamType = CursorUtil.getColumnIndexOrThrow(_cursor, "examType");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfOptionIds = CursorUtil.getColumnIndexOrThrow(_cursor, "optionIds");
          final int _cursorIndexOfOptionTexts = CursorUtil.getColumnIndexOrThrow(_cursor, "optionTexts");
          final int _cursorIndexOfCorrectOptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOptionId");
          final int _cursorIndexOfCorrectShortAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "correctShortAnswer");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTopicId;
            _tmpTopicId = _cursor.getString(_cursorIndexOfTopicId);
            final String _tmpExamType;
            _tmpExamType = _cursor.getString(_cursorIndexOfExamType);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final List<String> _tmpOptionIds;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfOptionIds);
            _tmpOptionIds = __stringListConverter.toList(_tmp);
            final List<String> _tmpOptionTexts;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfOptionTexts);
            _tmpOptionTexts = __stringListConverter.toList(_tmp_1);
            final String _tmpCorrectOptionId;
            if (_cursor.isNull(_cursorIndexOfCorrectOptionId)) {
              _tmpCorrectOptionId = null;
            } else {
              _tmpCorrectOptionId = _cursor.getString(_cursorIndexOfCorrectOptionId);
            }
            final String _tmpCorrectShortAnswer;
            if (_cursor.isNull(_cursorIndexOfCorrectShortAnswer)) {
              _tmpCorrectShortAnswer = null;
            } else {
              _tmpCorrectShortAnswer = _cursor.getString(_cursorIndexOfCorrectShortAnswer);
            }
            final String _tmpExplanation;
            _tmpExplanation = _cursor.getString(_cursorIndexOfExplanation);
            final int _tmpDifficulty;
            _tmpDifficulty = _cursor.getInt(_cursorIndexOfDifficulty);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item = new QuestionEntity(_tmpId,_tmpTopicId,_tmpExamType,_tmpText,_tmpImageUrl,_tmpOptionIds,_tmpOptionTexts,_tmpCorrectOptionId,_tmpCorrectShortAnswer,_tmpExplanation,_tmpDifficulty,_tmpUpdatedAtMillis);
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

  @Override
  public Object getRandomByTopic(final String topicId, final int limit,
      final Continuation<? super List<QuestionEntity>> $completion) {
    final String _sql = "SELECT * FROM questions WHERE topicId = ? ORDER BY RANDOM() LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, topicId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuestionEntity>>() {
      @Override
      @NonNull
      public List<QuestionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTopicId = CursorUtil.getColumnIndexOrThrow(_cursor, "topicId");
          final int _cursorIndexOfExamType = CursorUtil.getColumnIndexOrThrow(_cursor, "examType");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfOptionIds = CursorUtil.getColumnIndexOrThrow(_cursor, "optionIds");
          final int _cursorIndexOfOptionTexts = CursorUtil.getColumnIndexOrThrow(_cursor, "optionTexts");
          final int _cursorIndexOfCorrectOptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOptionId");
          final int _cursorIndexOfCorrectShortAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "correctShortAnswer");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTopicId;
            _tmpTopicId = _cursor.getString(_cursorIndexOfTopicId);
            final String _tmpExamType;
            _tmpExamType = _cursor.getString(_cursorIndexOfExamType);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final List<String> _tmpOptionIds;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfOptionIds);
            _tmpOptionIds = __stringListConverter.toList(_tmp);
            final List<String> _tmpOptionTexts;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfOptionTexts);
            _tmpOptionTexts = __stringListConverter.toList(_tmp_1);
            final String _tmpCorrectOptionId;
            if (_cursor.isNull(_cursorIndexOfCorrectOptionId)) {
              _tmpCorrectOptionId = null;
            } else {
              _tmpCorrectOptionId = _cursor.getString(_cursorIndexOfCorrectOptionId);
            }
            final String _tmpCorrectShortAnswer;
            if (_cursor.isNull(_cursorIndexOfCorrectShortAnswer)) {
              _tmpCorrectShortAnswer = null;
            } else {
              _tmpCorrectShortAnswer = _cursor.getString(_cursorIndexOfCorrectShortAnswer);
            }
            final String _tmpExplanation;
            _tmpExplanation = _cursor.getString(_cursorIndexOfExplanation);
            final int _tmpDifficulty;
            _tmpDifficulty = _cursor.getInt(_cursorIndexOfDifficulty);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item = new QuestionEntity(_tmpId,_tmpTopicId,_tmpExamType,_tmpText,_tmpImageUrl,_tmpOptionIds,_tmpOptionTexts,_tmpCorrectOptionId,_tmpCorrectShortAnswer,_tmpExplanation,_tmpDifficulty,_tmpUpdatedAtMillis);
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

  @Override
  public Object getByIds(final List<String> ids,
      final Continuation<? super List<QuestionEntity>> $completion) {
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT * FROM questions WHERE id IN (");
    final int _inputSize = ids.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (String _item : ids) {
      _statement.bindString(_argIndex, _item);
      _argIndex++;
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuestionEntity>>() {
      @Override
      @NonNull
      public List<QuestionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTopicId = CursorUtil.getColumnIndexOrThrow(_cursor, "topicId");
          final int _cursorIndexOfExamType = CursorUtil.getColumnIndexOrThrow(_cursor, "examType");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfOptionIds = CursorUtil.getColumnIndexOrThrow(_cursor, "optionIds");
          final int _cursorIndexOfOptionTexts = CursorUtil.getColumnIndexOrThrow(_cursor, "optionTexts");
          final int _cursorIndexOfCorrectOptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOptionId");
          final int _cursorIndexOfCorrectShortAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "correctShortAnswer");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionEntity _item_1;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTopicId;
            _tmpTopicId = _cursor.getString(_cursorIndexOfTopicId);
            final String _tmpExamType;
            _tmpExamType = _cursor.getString(_cursorIndexOfExamType);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final List<String> _tmpOptionIds;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfOptionIds);
            _tmpOptionIds = __stringListConverter.toList(_tmp);
            final List<String> _tmpOptionTexts;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfOptionTexts);
            _tmpOptionTexts = __stringListConverter.toList(_tmp_1);
            final String _tmpCorrectOptionId;
            if (_cursor.isNull(_cursorIndexOfCorrectOptionId)) {
              _tmpCorrectOptionId = null;
            } else {
              _tmpCorrectOptionId = _cursor.getString(_cursorIndexOfCorrectOptionId);
            }
            final String _tmpCorrectShortAnswer;
            if (_cursor.isNull(_cursorIndexOfCorrectShortAnswer)) {
              _tmpCorrectShortAnswer = null;
            } else {
              _tmpCorrectShortAnswer = _cursor.getString(_cursorIndexOfCorrectShortAnswer);
            }
            final String _tmpExplanation;
            _tmpExplanation = _cursor.getString(_cursorIndexOfExplanation);
            final int _tmpDifficulty;
            _tmpDifficulty = _cursor.getInt(_cursorIndexOfDifficulty);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item_1 = new QuestionEntity(_tmpId,_tmpTopicId,_tmpExamType,_tmpText,_tmpImageUrl,_tmpOptionIds,_tmpOptionTexts,_tmpCorrectOptionId,_tmpCorrectShortAnswer,_tmpExplanation,_tmpDifficulty,_tmpUpdatedAtMillis);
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
  public Object getLastUpdateTimestamp(final Continuation<? super Long> $completion) {
    final String _sql = "SELECT MAX(updatedAtMillis) FROM questions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final Long _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(0);
            }
            _result = _tmp;
          } else {
            _result = null;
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM questions";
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
