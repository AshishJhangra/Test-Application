package com.online.quizApp.service;

import com.online.quizApp.model.Question;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class QuestionsService {

    private final Map<Integer, Question> questions =  new HashMap<>();

    public void addQuiz(int id,String questionText,List<String> options,String correctAnswer ) throws Exception {

        if (questions.containsKey(id)){
            throw new Exception("Question already exists");
        }

        questions.put(id,new Question(id,questionText,options,correctAnswer));
    }

    public Question getQuestion(int id){
        return questions.get(id);
    }


    public List<Question> loadQuizzes() {
        return new ArrayList<>(questions.values());
    }

    public void editQues(int id,String questionText,List<String> options,String correctAnswer ) throws Exception{
        if(!questions.containsKey(id)){
            throw new Exception("Question not found");
        }
        questions.put(id,new Question(id,questionText,options,correctAnswer ));
    }

    public void removeQues(int id) throws  Exception{
        if(!questions.containsKey(id)){
            throw new Exception("Question does not exists.");
        }
        questions.remove(id);
    }

    public int calculateScore(Map<String,String> ans) {

        int score = 0;

        for (Map.Entry<String,String> entry : ans.entrySet()) {

            try {

                int questionId = Integer.parseInt(entry.getKey());
                String userAns = entry.getValue();

                Question question = questions.get(questionId);

                if (question != null && userAns.equals(question.getCorrectAnswer())) {
                    score++;
                }

            } catch (NumberFormatException e) {
                // ignore non-numeric keys like _csrf
            }

        }

        return score;
    }
}
