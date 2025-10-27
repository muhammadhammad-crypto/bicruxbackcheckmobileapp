package com.md.bi.adapter;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.md.bi.Model.Question;
import com.md.bi.R;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.List;

public class QuestionAdapter extends BaseAdapter {

    List<Question> questionList;
    private LayoutInflater layoutInflater;
    Context context;

    public QuestionAdapter(Context context, List<Question> questionList) {
        this.questionList = questionList;
        this.context = context;
        layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return questionList.size();
    }

    @Override
    public Object getItem(int i) {
        return questionList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    // Utility method to detect if text contains Urdu/Arabic characters
    private boolean isUrduText(String text) {
        if (text == null || text.isEmpty()) return false;
        // Check for Urdu/Arabic Unicode range (0600-06FF)
        for (char c : text.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.ARABIC) {
                return true;
            }
        }
        return false;
    }

    // Method to check if text is a JSON array
    private boolean isJsonArray(String text) {
        if (text == null || text.isEmpty()) return false;
        text = text.trim();
        return text.startsWith("[") && text.endsWith("]");
    }

    // Method to convert JSON array string to formatted bullet points
    private String formatArrayResponse(String arrayString) {
        try {
            JSONArray jsonArray = new JSONArray(arrayString);
            if (jsonArray.length() == 0) {
                return "No items";
            }

            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < jsonArray.length(); i++) {
                String item = jsonArray.getString(i);
                formatted.append("• ").append(item);
                if (i < jsonArray.length() - 1) {
                    formatted.append("\n");
                }
            }
            return formatted.toString();
        } catch (JSONException e) {
            e.printStackTrace();
            return arrayString; // Return original if parsing fails
        }
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = layoutInflater.inflate(R.layout.item_question, viewGroup, false);

        TextView title = (TextView) view.findViewById(R.id.tvTitle);
        TextView expectedLabel = (TextView) view.findViewById(R.id.tvExpectedLabel);
        TextView expected = (TextView) view.findViewById(R.id.tvExpected);
        TextView actualLabel = (TextView) view.findViewById(R.id.tvActualLabel);
        TextView actual = (TextView) view.findViewById(R.id.tvActual);

        Question question = questionList.get(i);

        // Set title and detect RTL
        title.setText(question.getTitle());
        if (isUrduText(question.getTitle())) {
            title.setTextDirection(View.TEXT_DIRECTION_RTL);
            title.setGravity(Gravity.RIGHT);
        } else {
            title.setTextDirection(View.TEXT_DIRECTION_LTR);
            title.setGravity(Gravity.LEFT);
        }

        // Set expected response with array formatting
        String expectedText = question.getExpected();
        if (isJsonArray(expectedText)) {
            expectedText = formatArrayResponse(expectedText);
        }
        expected.setText(expectedText);

        if (isUrduText(expectedText)) {
            expected.setTextDirection(View.TEXT_DIRECTION_RTL);
            expected.setGravity(Gravity.RIGHT);
        } else {
            expected.setTextDirection(View.TEXT_DIRECTION_LTR);
            expected.setGravity(Gravity.LEFT);
        }

        // Set actual response with array formatting
        String actualText = question.getActual();
        if (isJsonArray(actualText)) {
            actualText = formatArrayResponse(actualText);
        }
        actual.setText(actualText);

        if (isUrduText(actualText)) {
            actual.setTextDirection(View.TEXT_DIRECTION_RTL);
            actual.setGravity(Gravity.RIGHT);
        } else {
            actual.setTextDirection(View.TEXT_DIRECTION_LTR);
            actual.setGravity(Gravity.LEFT);
        }

        return view;
    }
}
