class SupportResourceProvider {
  async searchNearby() {
    throw new Error("SupportResourceProvider.searchNearby must be implemented");
  }
}

module.exports = { SupportResourceProvider };
