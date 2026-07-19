package ru.examprep.examprep.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.DBUtil;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class StatsDao_Impl implements StatsDao {
  private final RoomDatabase __db;

  public StatsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
  }

  @Override
  public Object subjectAccuracy(final Continuation<? super List<SubjectAccuracyRow>> $completion) {
    final String _sql = "\n"
            + "        SELECT s.name as subjectName,\n"
            + "               CAST(ROUND(SUM(CASE WHEN ua.isCorrect THEN 1 ELSE 0 END) * 100.0 / COUNT(*)) AS INTEGER) as percent\n"
            + "        FROM user_answers ua\n"
            + "        JOIN questions q ON q.id = ua.questionId\n"
            + "        JOIN topics t ON t.id = q.topicId\n"
            + "        JOIN subjects s ON s.id = t.subjectId\n"
            + "        GROUP BY s.name\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SubjectAccuracyRow>>() {
      @Override
      @NonNull
      public List<SubjectAccuracyRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSubjectName = 0;
          final int _cursorIndexOfPercent = 1;
          final List<SubjectAccuracyRow> _result = new ArrayList<SubjectAccuracyRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SubjectAccuracyRow _item;
            final String _tmpSubjectName;
            _tmpSubjectName = _cursor.getString(_cursorIndexOfSubjectName);
            final int _tmpPercent;
            _tmpPercent = _cursor.getInt(_cursorIndexOfPercent);
            _item = new SubjectAccuracyRow(_tmpSubjectName,_tmpPercent);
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
  public Object weeklyActivity(final Continuation<? super List<DayCountRow>> $completion) {
    final String _sql = "\n"
            + "        SELECT CAST(strftime('%w', answeredAtMillis / 1000, 'unixepoch') AS INTEGER) as dow,\n"
            + "               COUNT(*) as cnt\n"
            + "        FROM user_answers\n"
            + "        GROUP BY dow\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DayCountRow>>() {
      @Override
      @NonNull
      public List<DayCountRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDow = 0;
          final int _cursorIndexOfCnt = 1;
          final List<DayCountRow> _result = new ArrayList<DayCountRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayCountRow _item;
            final int _tmpDow;
            _tmpDow = _cursor.getInt(_cursorIndexOfDow);
            final int _tmpCnt;
            _tmpCnt = _cursor.getInt(_cursorIndexOfCnt);
            _item = new DayCountRow(_tmpDow,_tmpCnt);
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
