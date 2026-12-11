package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class VocatDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "VocatDB.db";
    private static final int DATABASE_VERSION = 4; // nếu sửa j thì tăng cái này lên là nó sửa đc từ nhá ae

    public static final String TABLE_VOCAB = "TuVung";
    public static final String COL_ID = "id";
    public static final String COL_TOPIC = "chu_de";
    public static final String COL_WORD = "tu_vung";
    public static final String COL_PHONETIC = "phien_am";
    public static final String COL_POS = "tu_loai";
    public static final String COL_MEANING = "nghia_tieng_viet";
    public static final String COL_ICON = "icon_res";
    public static final String COL_IS_LEARNED = "da_thuoc";   // 1: Đã thuộc, 0: Chưa thuộc
    public static final String COL_IS_FAVORITE = "yeu_thich"; // 1: Gắn sao, 0: Không

    public VocatDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_VOCAB + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TOPIC + " TEXT, " +
                COL_WORD + " TEXT, " +
                COL_PHONETIC + " TEXT, " +
                COL_POS + " TEXT, " +
                COL_MEANING + " TEXT, " +
                COL_ICON + " INTEGER, " +
                COL_IS_LEARNED + " INTEGER DEFAULT 0, " +
                COL_IS_FAVORITE + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);

        // Nạp toàn bộ 100 từ vựng cho 10 chủ đề từ file Excel của bạn
        insertAll100Words(db);
    }

    private void insertAll100Words(SQLiteDatabase db) {
        // 1. Giao tiếp
        addInitialWord(db, "Giao tiếp", "Greeting", "/ˈɡriːtɪŋ/", "Từ vựng", "Lời chào", R.drawable.icogniaotiep, 0, 0);
        addInitialWord(db, "Giao tiếp", "Conversation", "/ˌkɒnvəˈseɪʃən/", "Từ vựng", "Cuộc trò chuyện", R.drawable.icogniaotiep, 0, 0);
        addInitialWord(db, "Giao tiếp", "Introduction", "/ˌɪntrəˈdʌkʃən/", "Từ vựng", "Sự giới thiệu", R.drawable.icogniaotiep, 0, 0);
        addInitialWord(db, "Giao tiếp", "Question", "/ˈkwestʃən/", "Từ vựng", "Câu hỏi", R.drawable.icogniaotiep, 0, 0);
        addInitialWord(db, "Giao tiếp", "Answer", "/ˈɑːnsə(r)/", "Từ vựng", "Câu trả lời", R.drawable.icogniaotiep, 0, 0);


        // 2. Học tập
        addInitialWord(db, "Học tập", "Student", "/ˈstjuːdənt/", "Từ vựng", "Sinh viên", R.drawable.student, 0, 0);
        addInitialWord(db, "Học tập", "Teacher", "/ˈtiːtʃə(r)/", "Từ vựng", "Giáo viên", R.drawable.teacher, 0, 0);
        addInitialWord(db, "Học tập", "Subject", "/ˈsʌbdʒɪkt/", "Từ vựng", "Môn học", R.drawable.subj, 0, 0);
        addInitialWord(db, "Học tập", "Lesson", "/ˈlesən/", "Từ vựng", "Bài học", R.drawable.lesson, 0, 0);
        addInitialWord(db, "Học tập", "Homework", "/ˈhəʊmwɜːk/", "Từ vựng", "Bài tập về nhà", R.drawable.homework, 0, 0);


        // 3. Công nghệ
        addInitialWord(db, "Công nghệ", "Computer", "/kəmˈpjuːtə(r)/", "Từ vựng", "Máy tính", R.drawable.congnghe, 0, 0);
        addInitialWord(db, "Công nghệ", "Software", "/ˈsɒftweə(r)/", "Từ vựng", "Phần mềm", R.drawable.congnghe, 0, 0);
        addInitialWord(db, "Công nghệ", "Hardware", "/ˈhɑːdweə(r)/", "Từ vựng", "Phần cứng", R.drawable.congnghe, 0, 0);
        addInitialWord(db, "Công nghệ", "Application", "/ˌæplɪˈkeɪʃən/", "Từ vựng", "Ứng dụng", R.drawable.congnghe, 0, 0);
        addInitialWord(db, "Công nghệ", "Database", "/ˈdeɪtəbeɪs/", "Từ vựng", "Cơ sở dữ liệu", R.drawable.congnghe, 0, 0);

        // 4. Du lịch
        addInitialWord(db, "Du lịch", "Destination", "/ˌdestɪˈneɪʃən/", "Từ vựng", "Điểm đến", R.drawable.dulich, 0, 0);
        addInitialWord(db, "Du lịch", "Journey", "/ˈdʒɜːni/", "Từ vựng", "Hành trình", R.drawable.dulich, 0, 0);
        addInitialWord(db, "Du lịch", "Adventure", "/ədˈventʃə(r)/", "Từ vựng", "Cuộc phiêu lưu", R.drawable.dulich, 0, 0);
        addInitialWord(db, "Du lịch", "Passport", "/ˈpɑːspɔːt/", "Từ vựng", "Hộ chiếu", R.drawable.dulich, 0, 0);
        addInitialWord(db, "Du lịch", "Luggage", "/ˈlʌɡɪdʒ/", "Từ vựng", "Hành lý", R.drawable.dulich, 0, 0);


        // 5. Ẩm thực
        addInitialWord(db, "Ẩm thực", "Ingredient", "/ɪnˈɡriːdiənt/", "Từ vựng", "Nguyên liệu", R.drawable.amthuc, 0, 0);
        addInitialWord(db, "Ẩm thực", "Recipe", "/ˈresɪpi/", "Từ vựng", "Công thức nấu ăn", R.drawable.amthuc, 0, 0);
        addInitialWord(db, "Ẩm thực", "Cuisine", "/kwɪˈziːn/", "Từ vựng", "Ẩm thực", R.drawable.amthuc, 0, 0);
        addInitialWord(db, "Ẩm thực", "Breakfast", "/ˈbrekfəst/", "Từ vựng", "Bữa sáng", R.drawable.amthuc, 0, 0);
        addInitialWord(db, "Ẩm thực", "Beverage", "/ˈbevərɪdʒ/", "Từ vựng", "Đồ uống", R.drawable.amthuc, 0, 0);

        // 6. Sức khỏe
        addInitialWord(db, "Sức khỏe", "Health", "/helθ/", "Từ vựng", "Sức khỏe", R.drawable.suckhoe, 0, 0);
        addInitialWord(db, "Sức khỏe", "Exercise", "/ˈeksəsaɪz/", "Từ vựng", "Tập thể dục", R.drawable.suckhoe, 0, 0);
        addInitialWord(db, "Sức khỏe", "Nutrition", "/njuːˈtrɪʃən/", "Từ vựng", "Dinh dưỡng", R.drawable.suckhoe, 0, 0);
        addInitialWord(db, "Sức khỏe", "Symptom", "/ˈsɪmptəm/", "Từ vựng", "Triệu chứng", R.drawable.suckhoe, 0, 0);
        addInitialWord(db, "Sức khỏe", "Disease", "/dɪˈziːz/", "Từ vựng", "Bệnh tật", R.drawable.suckhoe, 0, 0);


        // 7. Môi trường
        addInitialWord(db, "Môi trường", "Environment", "/ɪnˈvaɪrənmənt/", "Từ vựng", "Môi trường", R.drawable.moitruong, 0, 0);
        addInitialWord(db, "Môi trường", "Pollution", "/pəˈluːʃən/", "Từ vựng", "Ô nhiễm", R.drawable.moitruong, 0, 0);
        addInitialWord(db, "Môi trường", "Climate", "/ˈklaɪmət/", "Từ vựng", "Khí hậu", R.drawable.moitruong, 0, 0);
        addInitialWord(db, "Môi trường", "Forest", "/ˈfɒrɪst/", "Từ vựng", "Rừng", R.drawable.moitruong, 0, 0);
        addInitialWord(db, "Môi trường", "Wildlife", "/ˈwaɪldlaɪf/", "Từ vựng", "Động vật hoang dã", R.drawable.moitruong, 0, 0);

        // 8. Kinh doanh
        addInitialWord(db, "Kinh doanh", "Business", "/ˈbɪznəs/", "Từ vựng", "Kinh doanh", R.drawable.kinhdoanh, 0, 0);
        addInitialWord(db, "Kinh doanh", "Customer", "/ˈkʌstəmə(r)/", "Từ vựng", "Khách hàng", R.drawable.kinhdoanh, 0, 0);
        addInitialWord(db, "Kinh doanh", "Company", "/ˈkʌmpəni/", "Từ vựng", "Công ty", R.drawable.kinhdoanh, 0, 0);
        addInitialWord(db, "Kinh doanh", "Employee", "/ɪmˈplɔɪiː/", "Từ vựng", "Nhân viên", R.drawable.kinhdoanh, 0, 0);
        addInitialWord(db, "Kinh doanh", "Manager", "/ˈmænɪdʒə(r)/", "Từ vựng", "Người quản lý", R.drawable.kinhdoanh, 0, 0);


        // 9. Giải trí (10 từ)
        addInitialWord(db, "Giải trí", "Entertainment", "/ˌentəˈteɪnmənt/", "Từ vựng", "Sự giải trí", R.drawable.giaitri, 0, 0);
        addInitialWord(db, "Giải trí", "Movie", "/ˈmuːvi/", "Từ vựng", "Phim", R.drawable.giaitri, 0, 0);
        addInitialWord(db, "Giải trí", "Music", "/ˈmjuːzɪk/", "Từ vựng", "Âm nhạc", R.drawable.giaitri, 0, 0);
        addInitialWord(db, "Giải trí", "Concert", "/ˈkɒnsət/", "Từ vựng", "Buổi hòa nhạc", R.drawable.giaitri, 0, 0);
        addInitialWord(db, "Giải trí", "Actor", "/ˈæktə(r)/", "Từ vựng", "Diễn viên nam", R.drawable.giaitri, 0, 0);


        // 10. Cảm xúc (10 từ)
        addInitialWord(db, "Cảm xúc", "Happiness", "/ˈhæpinəs/", "Từ vựng", "Hạnh phúc", R.drawable.happy, 0, 0);
        addInitialWord(db, "Cảm xúc", "Sadness", "/ˈsædnəs/", "Từ vựng", "Nỗi buồn", R.drawable.dangcapcaonhat, 0, 0);
        addInitialWord(db, "Cảm xúc", "Anger", "/ˈæŋɡə(r)/", "Từ vựng", "Sự tức giận", R.drawable.tucgian, 0, 0);
        addInitialWord(db, "Cảm xúc", "Fear", "/fɪə(r)/", "Từ vựng", "Nỗi sợ", R.drawable.noiso, 0, 0);
        addInitialWord(db, "Cảm xúc", "Surprise", "/səˈpraɪz/", "Từ vựng", "Sự ngạc nhiên", R.drawable.amz, 0, 0);

    }

    private void addInitialWord(SQLiteDatabase db, String topic, String word, String phonetic, String pos, String meaning, int icon, int learned, int fav) {
        ContentValues values = new ContentValues();
        values.put(COL_TOPIC, topic);
        values.put(COL_WORD, word);
        values.put(COL_PHONETIC, phonetic);
        values.put(COL_POS, pos);
        values.put(COL_MEANING, meaning);
        values.put(COL_ICON, icon);
        values.put(COL_IS_LEARNED, learned);
        values.put(COL_IS_FAVORITE, fav);
        db.insert(TABLE_VOCAB, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VOCAB);
        onCreate(db);
    }

    // 1. Lấy danh sách từ vựng theo Chủ đề
    public List<Vocabulary> getVocabByTopic(String topicName) {
        return readVocabulary(COL_TOPIC + "=?", new String[]{topicName});
    }

    public List<Vocabulary> getAllVocabulary() {
        return readVocabulary(null, null);
    }

    private List<Vocabulary> readVocabulary(String selection, String[] selectionArgs) {
        List<Vocabulary> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_VOCAB, null, selection, selectionArgs,
                null, null, COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                list.add(new Vocabulary(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TOPIC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONETIC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_POS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MEANING)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ICON)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_LEARNED)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_FAVORITE)) == 1
                ));
            }
        }
        return list;
    }

    // 2. Thêm từ vựng mới (cho nút "+ Thêm từ mới")
    public long insertVocabulary(String topic, String word, String phonetic, String pos, String meaning, int iconRes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TOPIC, topic);
        values.put(COL_WORD, word);
        values.put(COL_PHONETIC, phonetic);
        values.put(COL_POS, pos);
        values.put(COL_MEANING, meaning);
        values.put(COL_ICON, iconRes);
        values.put(COL_IS_LEARNED, 0);
        values.put(COL_IS_FAVORITE, 0);
        return db.insert(TABLE_VOCAB, null, values);
    }

    // 3. Cập nhật trạng thái Đã thuộc / Chưa thuộc
    public void updateLearnedStatus(int id, boolean isLearned) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_LEARNED, isLearned ? 1 : 0);
        db.update(TABLE_VOCAB, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // 4. Cập nhật trạng thái Yêu thích (ngôi sao vàng)
    public void updateFavoriteStatus(int id, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_FAVORITE, isFavorite ? 1 : 0);
        db.update(TABLE_VOCAB, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}
