package com.online.quizApp.controller;

import com.online.quizApp.model.Question;
import com.online.quizApp.service.QuestionsService;
import com.online.quizApp.service.QuizUserDetailsService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Controller

public class quizController {
    private final QuizUserDetailsService userDetailsService;
    private final QuestionsService questionsService;
    private final AuthenticationManager authenticationManager;

    public quizController(QuizUserDetailsService userDetailsService,QuestionsService questionsService, AuthenticationManager authenticationManager) {
        this.userDetailsService = userDetailsService;
        this.questionsService=questionsService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/login")
    public String getLogin() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String role
    ) {
        try {
            userDetailsService.registerUser(username, email, password, role);
        } catch (Exception userExistsAlready) {
            // Redirect to the /register endpoint
            return "redirect:/register?error";
        }
        // Authenticate the user programmatically
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        // Set the authentication in the SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Redirect to the /login endpoint
        return "redirect:/login?success";
    }

    @GetMapping("/addQuiz")
    public String getAddQuiz(){
        return "addQuiz";
    }

    @PostMapping("/addQuiz")
    public String postAddQuiz(
            @RequestParam int id,
            @RequestParam String questionText,
            @RequestParam List<String> options,
            @RequestParam String correctAnswer
            ) {
        try {
            questionsService.addQuiz(id, questionText, options, correctAnswer);
        } catch (Exception questionAlreadyExists) {
            return "redirect:/addQuiz?error";
        }
        return "redirect:/addQuiz?success";
    }

    @GetMapping("/editQuiz")
    public String getEditQuiz(@RequestParam int id, Model model) {

        Question question = questionsService.getQuestion(id);

        if (question == null) {
            return "redirect:/quizlist";
        }

        model.addAttribute("question", question);
        return "editQuiz";
    }


    @PostMapping("/editQuiz")
    public String putEditedQuiz(@RequestParam int id,
                                @RequestParam String questionText,
                                @RequestParam String optionA,
                                @RequestParam String optionB,
                                @RequestParam String optionC,
                                @RequestParam String optionD,
                                @RequestParam String correctAnswer) {

        List<String> options = List.of(optionA, optionB, optionC, optionD);

        try {
            questionsService.editQues(id, questionText, options, correctAnswer);
        } catch (Exception e) {
            return "redirect:/editQuiz?id=" + id + "&error";
        }

        return "redirect:/quizList?success";
    }


    @PostMapping("/deleteQues")
    public String deleteQuizQues(@RequestParam int id){
        try{
            questionsService.removeQues(id);
        } catch (Exception e) {
            return "redirect:/quizList?error";
        }
        return "redirect:/quizList?success";
    }

    @GetMapping("/quizList")
    public String getQuizList(Model model) {

        List<Question> questions = questionsService.loadQuizzes();

        model.addAttribute("quizList", questions);

        return "quizList";
    }

    @GetMapping("/quiz")
    public String getHome(Model model) {

        List<Question> questions = questionsService.loadQuizzes();

        model.addAttribute("questions", questions);

        return "quiz";
    }

    @PostMapping("/submitQuiz")
    public String submitQuiz(@RequestParam Map<String,String> answers, Model model) {

        int score = questionsService.calculateScore(answers);
        int totalQuestions = questionsService.loadQuizzes().size();

        double percentage = ((double) score / totalQuestions) * 100;

        String grade;

        if (percentage >= 80) {
            grade = "Excellent";
        } else if (percentage >= 60) {
            grade = "Good";
        } else if (percentage >= 40) {
            grade = "Average";
        } else {
            grade = "Fail";
        }

        model.addAttribute("score", score);
        model.addAttribute("total", totalQuestions);
        model.addAttribute("percentage", percentage);
        model.addAttribute("grade", grade);

        return "result";
    }


    @GetMapping("/result")
    public String getResult(){
        return "result";
    }

}
