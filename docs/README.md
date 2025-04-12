# LaTeX Docker Compilation

## Setup

Before starting, you need to grant execution permissions to the `run.sh` script:

```bash
chmod +x ./run.sh
```

The first time, Docker will download the necessary image, so be patient.

## Workflow

Once the container is running, you only need to modify the `.tex` files. The system will automatically detect changes and recompile `main.pdf` inside the `output/` folder.

## Project Structure

```
.
├── docker-compose.yml
├── groupdata.tex
├── local_macros.tex
├── logos
│   ├── DEI.pdf
│   └── logo-unipd800.pdf
├── main.tex
├── out
│   ├── logos
│   └── sections
│       ├── BLL
│       └── DLL
├── output
│   ├── main.aux
│   ├── main.fdb_latexmk
│   ├── main.fls
│   ├── main.log
│   └── main.pdf
├── run.sh
└── sections
    ├── BLL
    │   ├── ClassDiagram.tex
    │   ├── RESTAPIDetails.tex
    │   ├── RESTAPISummary.tex
    │   ├── RESTErrorCodes.tex
    │   └── SequenceDiagram.tex
    ├── BusinessLogicLayer.tex
    ├── Contributions.tex
    ├── DLL
    │   ├── ERSchema.tex
    │   └── OtherInformation.tex
    ├── DataLogicLayer.tex
    ├── MainFunctionalities.tex
    ├── Objectives.tex
    └── PresentationLogicLayer.tex
```

## Notes
- Ensure Docker is installed and running.
- The `output/` directory is ignored by Git to avoid unnecessary commits.
- Type crtl+C to stop the container when not needed.

