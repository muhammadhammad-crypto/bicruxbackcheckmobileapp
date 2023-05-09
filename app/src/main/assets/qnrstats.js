function getCurrentQuestionText(survey, questionName) {
  let text;
  survey.getAllQuestions().forEach((item, index) => {
    if (item.name == questionName) {
      if (item.choices.length) {
        let foundItem = item.choices.find((e) => e.value === item.value);
        if (foundItem) {
          text = foundItem.text.trim();
        }
      }
    }
  });
  return text;
}

const getAllQuestionsCount = (survey, pageInfoArray, questionTypes) => {
  let count = 0;
  let types = [];
  let questionSimilarTypesCounts = {};
  survey.getAllQuestions().forEach((item, index) => {
    types.push({ name: item.getType() });
    // count++;
  });
  for (let index = 0; index < questionTypes.length; index++) {
    const element = questionTypes[index];
    let filter = types.filter((item) => item.name == element);
    if (filter.length) {
      count += filter.length;
      questionSimilarTypesCounts[element] = filter.length;
    }
  }
  pageInfoArray = {
    ...pageInfoArray,
    questions: {
      ...pageInfoArray.questions,
      questionTypes: questionSimilarTypesCounts,
    },
  };
  pageInfoArray.questions.metaData.totalQuestions = count;
  return pageInfoArray;
};

const getCurrentPageQuestionTypeCounts = (survey, questionTypes) => {
  let types = [];
  let questionSimilarTypesCounts = {};
  survey.currentPage.questions.forEach((item) => {
    types.push({ name: item.getType() });
  });
  for (let index = 0; index < questionTypes.length; index++) {
    const element = questionTypes[index];
    let filter = types.filter((item) => item.name == element);
    if (filter.length) {
      questionSimilarTypesCounts[element] = filter.length;
    }
  }
  return questionSimilarTypesCounts;
};

const getPageTotalQuestionCounts = (survey) => {
  let totalQuestionsCount = 0;
  let types = [];
  survey.currentPage.questions.forEach((q) => {
    types.push({ name: q.getType() });
    if (
      q.getType() !== "microphone" &&
      q.getType() !== "file" &&
      q.getType() !== "html"
    ) {
      totalQuestionsCount++;
    }
  });

  return totalQuestionsCount;
};

const getPageTotalVisibleQuestionCounts = (survey) => {
  let totalVisibleQuestionsCount = 0;
  survey.currentPage.questions.forEach((q) => {
    if (q.isVisible) {
      totalVisibleQuestionsCount++;
    }
  });
  return totalVisibleQuestionsCount;
};

const handleChangeQuestionInfoForTextType = (
  current,
  pageInfoArray,
  pageStartDate,
  pageChangedStartTime,
  pageChangedStartDateTime,
  pageStartTime,
  options
) => {
  debugger
  let foundCurrentPage = pageInfoArray.pages.pagesInfo.find(
    (item) => item.pageName === survey.currentPage.name
  );

  if (foundCurrentPage) {
    let currentQuestion = foundCurrentPage.questionsInfo.find(
      (item) => item.id === options.question.name
    );
    if (currentQuestion) {
      let CurrentQuestionFoundTime = currentQuestion.attempt.find(
        (item) => item.startTime == pageStartTime
      );

      if (CurrentQuestionFoundTime) {
        CurrentQuestionFoundTime.value = options.value;
        CurrentQuestionFoundTime.endTime = current.toLocaleTimeString();
      } else {
        currentQuestion.attempt.push({
          startDate: pageStartDate,
          startTime: pageChangedStartTime,
          startDateTime: pageChangedStartDateTime,
          endDate: current.toLocaleDateString(),
          endTime: current.toLocaleTimeString(),
          endDateTime: current.toISOString(),
          visible: options.value ? true : false,
          value: options.value,
          text: options.name,
        });

        currentQuestion.attemptCount = ++currentQuestion.attemptCount;
      }
    }
  }
};

const getTotalPageCounts = (survey, pageInfoArray) => {
  let counts = 0;
  survey.pages.forEach((item) => {
    counts++;
  });
  pageInfoArray.pages.metaData.attemptPages = counts;
  return counts;
};

const getNonVisiblePageCounts = (options, pageInfoArray) => {
  if (options.isPrevPage) {
    pageInfoArray.pages.metaData.nonAttemptPages--;
  } else {
    pageInfoArray.pages.metaData.nonAttemptPages++;
  }
};

const handleChangeQuestionInfoForNonTextType = (
  current,
  pageInfoArray,
  pageStartDate,
  pageChangedStartTime,
  pageChangedStartDateTime,
  survey,
  options
) => {
  let foundCurrentPage = pageInfoArray.pages.pagesInfo.find(
    (item) => item.pageName === survey.currentPage.name
  );
  if (foundCurrentPage) {
    let currentQuestion = foundCurrentPage.questionsInfo.find(
      (item) => item.id === options.question.name
    );
    if (currentQuestion) {
      currentQuestion.attempt.push({
        startDate: pageStartDate,
        startTime: pageChangedStartTime,
        startDateTime: pageChangedStartDateTime,
        endDate: current.toLocaleDateString(),
        endTime: current.toLocaleTimeString(),
        endDateTime: current.toISOString(),
        value: options.value,
        visible: options.value ? true : false,
        text: getCurrentQuestionText(survey, options.name),
      });

      currentQuestion.attemptCount = ++currentQuestion.attemptCount;
    }
  }
};

const getCurrentPagesInfoAfterRenderPage = (
  pageInfoArray,
  survey,
  currentPageTimeDate
) => {
  let dateObj = {
    pageRenderDateTime: currentPageTimeDate.toISOString(),
    pageRenderDate: currentPageTimeDate.toLocaleDateString(),
    pageRenderTime: currentPageTimeDate.toLocaleTimeString(),
  };

  let findDuplicate = pageInfoArray.pages.pagesInfo.find(
    (item) => item.pageName === survey.activePage.name
  );
  if (findDuplicate) {
    findDuplicate.pageAttempts.push({
      ...dateObj,
    });
  } else {
    pageInfoArray.pages.pagesInfo.push({
      totalQuestions: getPageTotalQuestionCounts(survey),
      pageName: survey.activePage.name,
      pageAttempts: [{ ...dateObj }],
      questionsInfo: [],
    });
  }
};

const getCurrentPageInfoAtPageChanging = (
  survey,
  questionTypes,
  pageInfoArray
) => {
  let pageQuestionsTypeCounts = getCurrentPageQuestionTypeCounts(
    survey,
    questionTypes
  );
  let totalVisibleQuestionCounts = getPageTotalVisibleQuestionCounts(survey);
  let visibleQuestionsCount = 0;
  let totalQuestionsCount = 0;
  //Get all questions including questions located in the panel

  survey.currentPage.questions.forEach((q) => {
    totalQuestionsCount++;
    if (q.isVisible) {
      visibleQuestionsCount++;
    }
  });
  let findPage = pageInfoArray.pages.pagesInfo.find(
    (item) => item.pageName === survey.activePage.name
  );
  if (findPage) {
    findPage.totalVisibleQuestionCounts = totalVisibleQuestionCounts;
    findPage.questionTypes = pageQuestionsTypeCounts;
    let lastAttempt = findPage.pageAttempts[findPage.pageAttempts.length - 1];
    lastAttempt.visibleQuestionsCount = visibleQuestionsCount;
    lastAttempt.totalQuestionsCount = totalQuestionsCount;
  }
};

const getQuestionInfoAfterRenderQuestion = (pageInfoArray, survey, options) => {
  let findDuplicatePage = pageInfoArray.pages.pagesInfo.find(
    (item) => item.pageName === survey.activePage.name
  );
  if (findDuplicatePage) {
    let findDuplicate = findDuplicatePage?.questionsInfo.find(
      (item) => item.id === options.question.name
    );
    if (!findDuplicate) {
      findDuplicatePage.questionsInfo.push({
        id: options.question.name,
        pageName: survey.activePage.name,
        questionLabel: options.question.title,
        questionFirstTimeRender: pageStartDateTime,
        questionVisibleCount: 1,
        attemptCount: 0,
        questionType: options.question.getType(),
        attempt: [],
      });
    } else {
      findDuplicate.questionVisibleCount =
        findDuplicate.questionVisibleCount + 1;
    }
  }
};
