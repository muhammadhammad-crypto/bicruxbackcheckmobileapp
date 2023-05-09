function handleCompleteRegionSampleComposition(
  quotaAchievedItem,
  sampleCompositionJson,
  regionId, // user current region
  regionName // user current region id
) {
  let regionFound;
  if (
    regionId &&
    regionName &&
    sampleCompositionJson &&
    sampleCompositionJson.ProjectQuotaData.regionsInfo &&
    sampleCompositionJson.ProjectQuotaData.regionsInfo.regionRefData.length
  ) {
    if (sampleCompositionJson.ProjectQuotaData.data && sampleCompositionJson.ProjectQuotaData.data.length) {
      // old code start here
      // let regionFound = sampleCompositionJson.data.find(
      //   (item) => item._levelId === regionId && item._levelName === regionName
      // );
      // old code end here
      // code for merged and non merged item start here
      let region;
      let node = sampleCompositionJson.ProjectQuotaData.regionsInfo.regionRefData;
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
        regionFound = sampleCompositionJson.ProjectQuotaData.data.find(
          (item) => item._levelId === region.id
        );
      }
      // code for merged and non merged item end here
      if (regionFound) {
        // updating quota achieved item
        quotaAchievedItem = {
          ...regionFound,
          _mobileAchived: 1,
        };
        // updating sample composition json
        regionFound._mobileAchived = regionFound._mobileAchived + 1;
      }
    }
  }
  return quotaAchievedItem;
}