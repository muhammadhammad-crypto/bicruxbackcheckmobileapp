package com.md.bi.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.md.bi.Model.Question;
import com.md.bi.R;

import java.util.List;

public class QuestionAdapter extends BaseAdapter {


    List<Question> questionList;
    private LayoutInflater layoutInflater;
    Context context;

    public QuestionAdapter(Context context, List<Question> questionList){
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

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = layoutInflater.inflate(R.layout.item_question, viewGroup, false);
        TextView title = (TextView) view.findViewById(R.id.tvTitle);
        TextView expected = (TextView) view.findViewById(R.id.tvExpected);
        TextView actual = (TextView) view.findViewById(R.id.tvActual);
        title.setText(questionList.get(i).getTitle());
        expected.setText("Interviewer's Response:"+questionList.get(i).getExpected());
        actual.setText("BackChecker's Response:"+questionList.get(i).getActual());
        return view;
    }
}
