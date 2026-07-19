package ru.examprep.examprep.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;
import ru.examprep.examprep.data.local.entity.ExamVariantEntity;
import ru.examprep.examprep.data.local.entity.StringListConverter;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ExamVariantDao_Impl implements ExamVariantDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ExamVariantEntity> __insertionAdapterOfExamVariantEntity;

  private final StringListConverter __stringListConverter = new StringListConverter();

  public ExamVariantDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfExamVariantEntity = new EntityInsertionAdapter<ExamVariantEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `exam_variants` (`id`,`examType`,`createdAtMillis`,`questionIds`,`isCompleted`,`scorePercent`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExamVariantEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getExamType());
        statement.bindLong(3, entity.getCreatedAtMillis());
        final String _tmp = __stringListConverter.fromList(entity.getQuestionIds());
        statement.bindString(4, _tmp);
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(5, _tmp_1);
        if (entity.getScorePercent() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getScorePercent());
        }
      }
    };
  }

  @Override
  public Object upsert(final ExamVariantEntity variant,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfExamVariantEntity.insert(variant);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ExamVariantEntity>> observeAll() {
    final String _sql = "SELECT * FROM exam_variants ORDER BY createdAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"exam_variants"}, new Callable<List<ExamVariantEntity>>() {
      @Override
      @NonNull
      public List<ExamVariantEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfExamType = CursorUtil.getColumnIndexOrThrow(_cursor, "examType");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfQuestionIds = CursorUtil.getColumnIndexOrThrow(_cursor, "questionIds");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfScorePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "scorePercent");
          final List<ExamVariantEntity> _result = new ArrayList<ExamVariantEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExamVariantEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpExamType;
            _tmpExamType = _cursor.getString(_cursorIndexOfExamType);
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final List<String> _tmpQuestionIds;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfQuestionIds);
            _tmpQuestionIds = __stringListConverter.toList(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final Integer _tmpScorePercent;
            if (_cursor.isNull(_cursorIndexOfScorePercent)) {
              _tmpScorePercent = null;
            } else {
              _tmpScorePercent = _cursor.getInt(_cursorIndexOfScorePercent);
            }
            _item = new ExamVariantEntity(_tmpId,_tmpExamType,_tmpCreatedAtMillis,_tmpQuestionIds,_tmpIsCompleted,_tmpScorePercent);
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
  public Object getById(final String id,
      final Continuation<? super ExamVariantEntity> $completion) {
    final String _sql = "SELECT * FROM exam_variants WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ExamVariantEntity>() {
      @Override
      @Nullable
      public ExamVariantEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfExamType = CursorUtil.getColumnIndexOrThrow(_cursor, "examType");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfQuestionIds = CursorUtil.getColumnIndexOrThrow(_cursor, "questionIds");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfScorePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "scorePercent");
          final ExamVariantEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpExamType;
            _tmpExamType = _cursor.getString(_cursorIndexOfExamType);
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final List<String> _tmpQuestionIds;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfQuestionIds);
            _tmpQuestionIds = __stringListConverter.toList(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final Integer _tmpScorePercent;
            if (_cursor.isNull(_cursorIndexOfScorePercent)) {
              _tmpScorePercent = null;
            } else {
              _tmpScorePercent = _cursor.getInt(_cursorIndexOfScorePercent);
            }
            _result = new ExamVariantEntity(_tmpId,_tmpExamType,_tmpCreatedAtMillis,_tmpQuestionIds,_tmpIsCompleted,_tmpScorePercent);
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
  public Object completedCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM exam_variants WHERE isCompleted = 1";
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
