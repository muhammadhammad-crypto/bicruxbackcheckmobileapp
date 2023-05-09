let counter = 0;
// to check if clicked question is exit in quota json columns
function isQuestionExits(questionName, quotaJson) {
  let exit = false;
  for (
    let index = 0;
    index < quotaJson.ProjectQuotaData.tableInfo.cols.length;
    index++
  ) {
    const element = quotaJson.ProjectQuotaData.tableInfo.cols[index];
    if (element === questionName) {
      exit = true;
    }
  }
  return exit;
}
// get selected  questiona values
function getQuestionValue(questionName, survey) {
  let text;
  survey.getAllQuestions().forEach((item, index) => {
    if (item.name == questionName) {
      if (item.choices && item.choices.length) {
        let foundItem = item.choices.find((e) => e?.value === item?.value);
        if (foundItem) {
          text = foundItem.text;
        }
      }
    }
  });
  return text;
}
// to check if question is already iterated to avoid duplication of those question that are sent
// when quota is defined
function getIteratedQuestion(questionName, iteratedQuestion) {
  let findItem = iteratedQuestion.find((item) => item === questionName);
  if (findItem) {
    return true;
  } else {
    return false;
  }
}
// get selected  questiona text and value
function getQuestionValueAndText(questionName, survey) {
  let text;
  survey.getAllQuestions().forEach((item, index) => {
    if (item.name == questionName) {
      if (item.choices && item.choices.length) {
        let foundItem = item.choices.find((e) => e.value === item.value);
        if (foundItem) {
          text = {
            text: foundItem.text,
            value: foundItem.value,
          };
        }
      }
    }
  });
  return text;
}
function abcfnc(
  options,
  quotaJson,
  iteratedQuestion,
  //   counter,
  quotaAchievedItem,
  survey,
  regionId, // user current region
  regionName // user current region id
) {
  let isBottomUpApproach = false;
  // if(quotaJson.ProjectQuotaData.tableInfo.cols.length && quotaJson.ProjectQuotaData.regionsData.length)
  for (
    let index = 0;
    index < quotaJson.ProjectQuotaData.tableInfo.cols.length;
    index++
  ) {
    const element = quotaJson.ProjectQuotaData.tableInfo.cols[index];
    if (
      element == options.name &&
      !getIteratedQuestion(options.name, iteratedQuestion)
    ) {
      iteratedQuestion.push(options.name);
      counter++;
    }
    // if counter value and quota's columns are equal then validate
    if (counter == quotaJson.ProjectQuotaData.tableInfo.cols.length) {
      isBottomUpApproach = true;
    }
    if (isBottomUpApproach) {
      let findItem;
      let mergedLevelElement;
      for (
        let index = 0;
        index < quotaJson.ProjectQuotaData.regionsInfo.regionRefData.length;
        index++
      ) {
        // huzaifa's json
        // finding level
        if (!findItem) {
          mergedLevelElement =
            quotaJson.ProjectQuotaData.regionsInfo.regionRefData[index];
        }
        if (!findItem && mergedLevelElement) {
          if (
            mergedLevelElement.name == regionName &&
            mergedLevelElement.id == regionId &&
            !findItem
          ) {
            findItem = mergedLevelElement;
            // this part is checking if item merged with other items like isb/rwp
            if (
              findItem &&
              mergedLevelElement.choices &&
              mergedLevelElement.choices.length
            ) {
              mergedLevelElement =
                quotaJson.ProjectQuotaData.regionsInfo.regionsData.find(
                  (el) => el.id == mergedLevelElement.id
                );
            }
          }
          // this part is checking if item merged with other items like isb/rwp
          if (
            !findItem &&
            mergedLevelElement.choices &&
            mergedLevelElement.choices.length
          ) {
            findItem = mergedLevelElement.choices.find(
              (e) => e.name == regionName && e.id == regionId && !findItem
            );
            if (findItem) {
              mergedLevelElement =
                quotaJson.ProjectQuotaData.regionsInfo.regionsData.find(
                  (el) => el.id == mergedLevelElement.id
                );
            }
          }
        }
      }
      if (findItem) {
        let cols = quotaJson.ProjectQuotaData.tableInfo.cols;
        let flatArray = quotaJson.ProjectQuotaData.data.flat();
        // fawwad's json
        let colsLength = quotaJson.ProjectQuotaData.tableInfo.cols;
        let obj = {
          _level: mergedLevelElement?.name,
          _levelId: mergedLevelElement?.id,
        };
        // getting question values which are selected by user
        for (let index = 0; index < colsLength.length; index++) {
          const element = colsLength[index];
          obj[element] = getQuestionValue(element, survey);
        }
        let filter;
        let done = false;
  // comparing filter objece with quota to find one item that match all values
          for (const [key, value] of Object.entries(obj)) {
            if (!done) {
              filter = flatArray.filter((item) =>
                item[key] == value
              );
              done = true;
            } else {
              filter = filter.filter((item) =>
               item[key] == value
              );
              // because it will always return 1 item in array
              quotaAchievedItem = { ...filter[0] };
            }
          }
        if (filter.length === 1) {
          if (
            (Number(filter[0]._mobileAchived) +
              Number(filter[0]._serverAchived) ==
              Number(filter[0]._target) &&
              isQuestionExits(options.name, quotaJson)) ||
            (Number(filter[0]._mobileAchived) +
              Number(filter[0]._serverAchived) >=
              Number(filter[0]._target) &&
              isQuestionExits(options.name, quotaJson))
          ) {
            // status = true;
            // errorMessage = "Quota Achieved!";
            options.error = "Your quota has been exceeded.";
          } else {
            if (
              Number(filter[0]._mobileAchived) == Number(filter[0]._cap) &&
              isQuestionExits(options.name, quotaJson)
            ) {
              options.error = "Please Sync first before proceeding!";
              // status = true;
              // errorMessage = "Please Sync first before proceeding!";
            }
          }
        }
      }
    }
  }
  return quotaAchievedItem;
}
function handleCompleteButtomUpApproach(
  quotaAchievedItem,
  quotaJson,
  iteratedQuestion,
  survey
) {
  // iterating over quota array to find perticular object in which achieved value needs
  // to be changed
  let findItem;
  // adding text and value of question in answer's object which is filled by user
  let date = new Date();
  quotaAchievedItem.timeStamp = date.toLocaleString();
  quotaAchievedItem._mobileAchived = 1;
    //quotaAchievedItem._mobileAchived = quotaAchievedItem._mobileAchived + 1;
  let colsLength = quotaJson.ProjectQuotaData.tableInfo.cols;
  for (let index = 0; index < colsLength.length; index++) {
    const question = colsLength[index];
    quotaAchievedItem[question] = getQuestionValueAndText(question, survey);
  }
  for (let i = 0; i < quotaJson.ProjectQuotaData.data.length; i++) {
    const element = quotaJson.ProjectQuotaData.data[i];
    if (!findItem && element.length) {
      findItem = element.find(
        (item) =>
          item._id === quotaAchievedItem._id &&
          item._level === quotaAchievedItem._level
      );
      if (findItem) {
        // increasing quota value
        findItem._mobileAchived = findItem._mobileAchived + 1;
        counter = 0;
        iteratedQuestion = [];
      }
    }
  }
  return quotaAchievedItem;
}