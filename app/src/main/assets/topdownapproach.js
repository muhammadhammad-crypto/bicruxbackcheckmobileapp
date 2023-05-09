// get selected  questiona values
function getValue(questionName, surveyObject) {
  let text;
  surveyObject.getAllQuestions().forEach((item) => {
    if (item.name == questionName.name) {
      if (item.choices && item.choices.length) {
        let foundChoice = item.choices.find((e) => e.value === item.value);
        if (foundChoice) {
          text = foundChoice.text;
        }
      }
    }
  });
  return text;
}
// to check if clicked question is exit in quota json columns
function isQuestionAndOptionExits(question, foundRegion, surveyObject) {
  let questionExist = false;
  let findQuestion;
  if (foundRegion.data && foundRegion.data.length) {
    let flatArray = foundRegion.data.flat();
if (!findQuestion) {
      findQuestion = flatArray.find((item) =>
        item._questionName == question.name &&
        item._optionName == getValue(question, surveyObject)
      );
    }
    if (findQuestion) {
      questionExist = true;
    }
  }
  return findQuestion;
}
// this approach will find the question in inter lock quota that is clicked by user then it will check
// perticular question in user current Region if match then it will check if target is over exceeded
// it will stop the user to attempt the questionnaire
function topToButtomApproach(
   currentQuestion,
  survey,
  interLockQuotaJson,
  regionId,
  regionName,
  quotaAchievedItem
) {
  let foundRegion;
  let status = false;
  let errorMessage;
  let question;
  // old code start here
  // for (let index = 0; index < interLockQuotaJson.data.length; index++) {
  //   const region = interLockQuotaJson.data[index];
  //   if (
  //     !foundRegion &&
  //     region.id === regionId &&
  //     region.level_name === regionName
  //   ) {
  //     foundRegion = region;
  //   }
  // }
  // old code end here
  // code for merged and non merged item start here
  let region;
  let node = interLockQuotaJson.ProjectQuotaData.regionsInfo.regionRefData;
  for (let index = 0; index < node.length; index++) {
    const element = node[index];
    if (!region && element.id == regionId && element.name == regionName) {
      region = element;
    }
    if (!region && element.choices && element.choices.length) {
      let item = element.choices.find(
        (e) => e.id == regionId && e.name == regionName
      );
      if (item) {
        region = element;
      }
    }
  }
  if (region) {
    foundRegion = interLockQuotaJson.ProjectQuotaData.data.find((item) => item.id === region.id);
  }
  // code for merged and non merged item end here
  if (foundRegion) {
    question = isQuestionAndOptionExits(currentQuestion, foundRegion, survey);
    if (question) {
      // quotaAchievedItem[question._questionName] = question._optionName;
      if (
        Number(question._mobileAchived) + Number(question._serverAchived) ==
          Number(question._target) ||
        Number(question._mobileAchived) + Number(question._serverAchived) >=
          Number(question._target)
      ) {
        status = true;
        errorMessage = "Your quota has been exceeded.";
      } else {
        if (Number(question._mobileAchived) == Number(question._cap)) {
          status = true;
          errorMessage = "Please Sync first before proceeding!";
        }
      }
    } else {
      status = false;
      errorMessage = "";
    }
  }
  return {
    status,
    errorMessage,
  };
}

function handleCompleteTopDownApproach(
  quotaAchievedItem,
  interLockQuotaJson,
  regionId,
  regionName,
  survey
) {
  let arr = [];
  survey.getAllQuestions().forEach((item) => {
    for (
      let index = 0;
      index < interLockQuotaJson.ProjectQuotaData.tableInfo.cols.length;
      index++
    ) {
      const element = interLockQuotaJson.ProjectQuotaData.tableInfo.cols[index];
      if (item.name == element) {
        if (item.choices && item.choices.length) {
          let foundChoice = item.choices.find((e) => e.value === item.value);
          if (foundChoice) {
            arr.push({
              _questionName: item.name,
              _optionName: foundChoice.text,
              _optionValue: foundChoice.value,
            });
          }
        }
      }
    }
  });
  let date = new Date();
  quotaAchievedItem.timeStamp = date.toLocaleString();
  quotaAchievedItem.id = regionId;
  quotaAchievedItem.level = regionName;
  if (arr && arr.length) {
    for (let index = 0; index < arr.length; index++) {
      const element = arr[index];
      for (
        let subIndex = 0;
        subIndex < interLockQuotaJson.ProjectQuotaData.data.length;
        subIndex++
      ) {
        const subElement = interLockQuotaJson.ProjectQuotaData.data[subIndex];
        if (
          subElement.id === regionId &&
          subElement.level_name === regionName
        ) {
          for (
            let dataIndex = 0;
            dataIndex < subElement.data.length;
            dataIndex++
          ) {
            const dataElement = subElement.data[dataIndex];
            for (
              let subDataIndex = 0;
              subDataIndex < dataElement.length;
              subDataIndex++
            ) {
              const subDataElement = dataElement[subDataIndex];
              if (
                subDataElement._questionName === element._questionName &&
                subDataElement._optionName === element._optionName &&
                subElement.id === regionId &&
                subElement.level_name === regionName
              ) {
                arr[index] = {
                  ...arr[index],
                  ...subDataElement,
                  _mobileAchived: 1,
                };
                subDataElement._mobileAchived =
                  subDataElement._mobileAchived + 1;
              }
            }
          }
        }
      }
    }
  }
  console.log("quotaJosnInerLock", interLockQuotaJson.ProjectQuotaData);
  return {
    ...quotaAchievedItem,
    questions: arr,
  };
}